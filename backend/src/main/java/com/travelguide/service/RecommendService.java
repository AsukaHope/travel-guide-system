package com.travelguide.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.travelguide.entity.BrowseRecord;
import com.travelguide.entity.Comment;
import com.travelguide.entity.Favorite;
import com.travelguide.entity.Guide;
import com.travelguide.entity.GuideTag;
import com.travelguide.entity.Tag;
import com.travelguide.mapper.BrowseRecordMapper;
import com.travelguide.mapper.CommentMapper;
import com.travelguide.mapper.FavoriteMapper;
import com.travelguide.mapper.GuideMapper;
import com.travelguide.mapper.GuideTagMapper;
import com.travelguide.mapper.TagMapper;
import com.travelguide.security.SecurityUtils;
import com.travelguide.vo.GuideVO;
import com.travelguide.vo.RecommendResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 个性化攻略推荐（轻量、可解释、可落地）。
 *
 * 策略：
 * 1) 隐式反馈权重：收藏 3、完整阅读 2、评论 2、普通浏览 1（同一攻略取最大权重）；
 * 2) 用反馈过的攻略标签累计得到用户“标签偏好向量”；
 * 3) 候选攻略：已发布、用户尚未收藏/浏览/评论过的攻略；
 * 4) 相似度：攻略标签向量与用户偏好向量的余弦相似度；
 * 5) 综合得分：score = 0.7 * 相似度 + 0.3 * 热度归一化；
 * 6) 冷启动（未登录 / 无行为 / 无相似候选）：回退热门攻略；
 * 7) 返回推荐理由，供前端展示。
 */
@Service
@RequiredArgsConstructor
public class RecommendService {

    public static final String HOT_CACHE_KEY = "hot:guides:top20";
    private static final Duration HOT_CACHE_TTL = Duration.ofMinutes(5);

    private static final double W_SIMILARITY = 0.7;
    private static final double W_HOTNESS = 0.3;

    private final GuideMapper guideMapper;
    private final GuideTagMapper guideTagMapper;
    private final TagMapper tagMapper;
    private final FavoriteMapper favoriteMapper;
    private final BrowseRecordMapper browseRecordMapper;
    private final CommentMapper commentMapper;
    private final GuideAssembler guideAssembler;
    private final CacheService cacheService;

    public RecommendResultVO recommend(int limit) {
        int n = normalizeLimit(limit);
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return hotResult(n, "热门攻略推荐");
        }
        List<Guide> all = guideMapper.selectList(
                new LambdaQueryWrapper<Guide>().eq(Guide::getStatus, "PUBLISHED"));
        if (all.isEmpty()) {
            return new RecommendResultVO("HOT", "暂无已发布攻略", List.of());
        }

        // 1) 用户隐式反馈 -> 攻略权重
        Map<Long, Double> guideWeights = buildGuideWeights(userId);
        if (guideWeights.isEmpty()) {
            return hotResult(n, "冷启动：为你推荐热门攻略");
        }

        // 2) 标签向量
        Map<Long, List<Long>> guideTags = loadGuideTags(all);
        Map<Long, Double> preference = new HashMap<>();
        for (Map.Entry<Long, Double> entry : guideWeights.entrySet()) {
            for (Long tagId : guideTags.getOrDefault(entry.getKey(), List.of())) {
                preference.merge(tagId, entry.getValue(), Double::sum);
            }
        }
        if (preference.isEmpty()) {
            return hotResult(n, "冷启动：为你推荐热门攻略");
        }

        double prefNorm = Math.sqrt(preference.values().stream()
                .mapToDouble(v -> v * v).sum());
        double maxHot = all.stream().mapToDouble(this::hotScore).max().orElse(1.0);
        if (maxHot <= 0) {
            maxHot = 1.0;
        }
        Set<Long> seen = new HashSet<>(guideWeights.keySet());

        List<Scored> scored = new ArrayList<>();
        boolean anySimilarity = false;
        for (Guide guide : all) {
            if (seen.contains(guide.getId())) {
                continue;
            }
            List<Long> tagIds = guideTags.getOrDefault(guide.getId(), List.of());
            double dot = 0.0;
            for (Long tagId : tagIds) {
                dot += preference.getOrDefault(tagId, 0.0);
            }
            double guideNorm = Math.sqrt(tagIds.size());
            double similarity = (prefNorm == 0 || guideNorm == 0) ? 0.0 : dot / (prefNorm * guideNorm);
            if (similarity > 0) {
                anySimilarity = true;
            }
            double hotPart = hotScore(guide) / maxHot;
            double score = W_SIMILARITY * similarity + W_HOTNESS * hotPart;
            scored.add(new Scored(guide, score, similarity));
        }
        if (scored.isEmpty() || !anySimilarity) {
            return hotResult(n, "热门攻略推荐");
        }
        scored.sort(Comparator
                .comparingDouble(Scored::score).reversed()
                .thenComparing(s -> hotScore(s.guide()), Comparator.reverseOrder()));

        List<Guide> top = scored.stream().limit(n).map(Scored::guide).toList();
        return new RecommendResultVO("PERSONALIZED", buildReason(preference, top, guideTags),
                guideAssembler.toVOList(top));
    }

    /**
     * 热门攻略（按 浏览量 + 收藏*3 + 评论*2 排序），带 Redis 缓存，缓存不可用时自动回退数据库。
     */
    public List<Guide> hotGuides(int limit) {
        int n = normalizeLimit(limit);
        String cached = cacheService.get(HOT_CACHE_KEY);
        if (StringUtils.hasText(cached)) {
            List<Long> ids = new ArrayList<>();
            for (String part : cached.split(",")) {
                try {
                    ids.add(Long.parseLong(part.trim()));
                } catch (NumberFormatException ignored) {
                    // 忽略脏数据
                }
            }
            if (!ids.isEmpty()) {
                Map<Long, Guide> guideMap = guideMapper.selectBatchIds(ids).stream()
                        .collect(Collectors.toMap(Guide::getId, g -> g, (a, b) -> a));
                List<Guide> ordered = ids.stream().map(guideMap::get)
                        .filter(Objects::nonNull).limit(n).toList();
                if (!ordered.isEmpty()) {
                    return ordered;
                }
            }
        }

        List<Guide> all = guideMapper.selectList(
                new LambdaQueryWrapper<Guide>().eq(Guide::getStatus, "PUBLISHED"));
        all.sort(Comparator.comparingDouble(this::hotScore).reversed()
                .thenComparing(g -> g.getId() == null ? 0L : g.getId(), Comparator.reverseOrder()));
        List<Guide> top20 = all.stream().limit(20).toList();
        String ids = top20.stream().map(g -> String.valueOf(g.getId())).collect(Collectors.joining(","));
        cacheService.set(HOT_CACHE_KEY, ids, HOT_CACHE_TTL);
        return top20.stream().limit(n).toList();
    }

    public RecommendResultVO hot(int limit) {
        return hotResult(normalizeLimit(limit), "热门攻略推荐");
    }

    public RecommendResultVO hotResult(int limit, String reason) {
        List<GuideVO> items = guideAssembler.toVOList(hotGuides(limit));
        return new RecommendResultVO("HOT", reason, items);
    }

    private Map<Long, Double> buildGuideWeights(Long userId) {
        Map<Long, Double> weights = new HashMap<>();
        favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId))
                .forEach(f -> weights.merge(f.getGuideId(), 3.0, Math::max));
        browseRecordMapper.selectList(new LambdaQueryWrapper<BrowseRecord>().eq(BrowseRecord::getUserId, userId))
                .forEach(b -> weights.merge(b.getGuideId(),
                        (b.getIsFullRead() != null && b.getIsFullRead() == 1) ? 2.0 : 1.0, Math::max));
        commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getUserId, userId)
                        .eq(Comment::getStatus, 1))
                .forEach(c -> weights.merge(c.getGuideId(), 2.0, Math::max));
        return weights;
    }

    private Map<Long, List<Long>> loadGuideTags(List<Guide> guides) {
        List<Long> guideIds = guides.stream().map(Guide::getId).toList();
        List<GuideTag> relations = guideTagMapper.selectList(
                new LambdaQueryWrapper<GuideTag>().in(GuideTag::getGuideId, guideIds));
        Map<Long, List<Long>> map = new HashMap<>();
        for (GuideTag relation : relations) {
            map.computeIfAbsent(relation.getGuideId(), k -> new ArrayList<>()).add(relation.getTagId());
        }
        return map;
    }

    private double hotScore(Guide guide) {
        int views = guide.getViews() == null ? 0 : guide.getViews();
        int favorites = guide.getFavoriteCount() == null ? 0 : guide.getFavoriteCount();
        int comments = guide.getCommentCount() == null ? 0 : guide.getCommentCount();
        return views + favorites * 3.0 + comments * 2.0;
    }

    private String buildReason(Map<Long, Double> preference, List<Guide> top,
                               Map<Long, List<Long>> guideTags) {
        // 只从“本次推荐结果中实际命中且偏好值为正”的标签里挑选理由标签
        Set<Long> hitTagIds = new HashSet<>();
        for (Guide guide : top) {
            for (Long tagId : guideTags.getOrDefault(guide.getId(), List.of())) {
                if (preference.getOrDefault(tagId, 0.0) > 0) {
                    hitTagIds.add(tagId);
                }
            }
        }
        List<Long> topTagIds = hitTagIds.stream()
                .sorted((a, b) -> Double.compare(preference.getOrDefault(b, 0.0), preference.getOrDefault(a, 0.0)))
                .limit(2)
                .toList();
        if (topTagIds.isEmpty()) {
            return "根据你的兴趣偏好推荐";
        }
        Map<Long, Tag> tagMap = tagMapper.selectBatchIds(topTagIds).stream()
                .collect(Collectors.toMap(Tag::getId, t -> t, (a, b) -> a));
        String names = topTagIds.stream().map(tagMap::get).filter(Objects::nonNull)
                .map(Tag::getName).collect(Collectors.joining("、"));
        if (names.isEmpty()) {
            return "根据你的兴趣偏好推荐";
        }
        return "根据你浏览、收藏过的【" + names + "】类攻略推荐";
    }

    private static int normalizeLimit(int limit) {
        if (limit < 1) {
            return 6;
        }
        return Math.min(limit, 20);
    }

    private record Scored(Guide guide, double score, double similarity) {
    }
}
