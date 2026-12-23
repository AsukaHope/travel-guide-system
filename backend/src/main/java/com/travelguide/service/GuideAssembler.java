package com.travelguide.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.travelguide.entity.Guide;
import com.travelguide.entity.GuideTag;
import com.travelguide.entity.RouteNode;
import com.travelguide.entity.ScenicSpot;
import com.travelguide.entity.Tag;
import com.travelguide.entity.User;
import com.travelguide.mapper.GuideTagMapper;
import com.travelguide.mapper.RouteNodeMapper;
import com.travelguide.mapper.ScenicSpotMapper;
import com.travelguide.mapper.TagMapper;
import com.travelguide.mapper.UserMapper;
import com.travelguide.vo.AuthorVO;
import com.travelguide.vo.GuideDetailVO;
import com.travelguide.vo.GuideVO;
import com.travelguide.vo.TagVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 把 Guide 实体组装为前端需要的 VO（批量加载关联数据，避免 N+1）。
 */
@Component
@RequiredArgsConstructor
public class GuideAssembler {

    private final GuideTagMapper guideTagMapper;
    private final TagMapper tagMapper;
    private final ScenicSpotMapper scenicSpotMapper;
    private final UserMapper userMapper;
    private final RouteNodeMapper routeNodeMapper;

    public List<GuideVO> toVOList(List<Guide> guides) {
        if (guides == null || guides.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> guideIds = guides.stream().map(Guide::getId).toList();

        List<GuideTag> guideTags = guideTagMapper.selectList(
                new LambdaQueryWrapper<GuideTag>().in(GuideTag::getGuideId, guideIds));
        Map<Long, List<Long>> guideTagIds = new HashMap<>();
        Set<Long> allTagIds = new HashSet<>();
        for (GuideTag gt : guideTags) {
            guideTagIds.computeIfAbsent(gt.getGuideId(), k -> new ArrayList<>()).add(gt.getTagId());
            allTagIds.add(gt.getTagId());
        }
        Map<Long, Tag> tagMap = allTagIds.isEmpty() ? Map.of()
                : tagMapper.selectBatchIds(allTagIds).stream()
                        .collect(Collectors.toMap(Tag::getId, t -> t, (a, b) -> a));

        Set<Long> scenicIds = guides.stream().map(Guide::getScenicSpotId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> scenicNames = scenicIds.isEmpty() ? Map.of()
                : scenicSpotMapper.selectBatchIds(scenicIds).stream()
                        .collect(Collectors.toMap(ScenicSpot::getId, ScenicSpot::getName, (a, b) -> a));

        Set<Long> userIds = guides.stream().map(Guide::getUserId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, User> userMap = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream()
                        .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));

        List<GuideVO> result = new ArrayList<>();
        for (Guide g : guides) {
            GuideVO vo = new GuideVO();
            vo.setId(g.getId());
            vo.setTitle(g.getTitle());
            vo.setCoverImage(g.getCoverImage());
            vo.setDestination(g.getDestination());
            vo.setScenicSpotId(g.getScenicSpotId());
            vo.setScenicSpotName(g.getScenicSpotId() == null ? null : scenicNames.get(g.getScenicSpotId()));
            vo.setDays(g.getDays());
            vo.setSeason(g.getSeason());
            vo.setBudgetLevel(g.getBudgetLevel());
            vo.setBudgetMin(g.getBudgetMin());
            vo.setBudgetMax(g.getBudgetMax());
            vo.setTravelType(g.getTravelType());
            vo.setTimeType(g.getTimeType());
            vo.setSummary(g.getSummary());
            vo.setViews(g.getViews());
            vo.setFavoriteCount(g.getFavoriteCount());
            vo.setCommentCount(g.getCommentCount());
            vo.setStatus(g.getStatus());
            vo.setCreatedAt(g.getCreatedAt());
            vo.setAuthorId(g.getUserId());
            User author = userMap.get(g.getUserId());
            if (author != null) {
                vo.setAuthorNickname(author.getNickname() != null ? author.getNickname() : author.getUsername());
            }
            List<TagVO> tags = new ArrayList<>();
            for (Long tagId : guideTagIds.getOrDefault(g.getId(), List.of())) {
                Tag tag = tagMap.get(tagId);
                if (tag != null) {
                    tags.add(TagVO.from(tag));
                }
            }
            vo.setTags(tags);
            result.add(vo);
        }
        return result;
    }

    public GuideDetailVO toDetail(Guide g, boolean favorited) {
        GuideVO base = toVOList(List.of(g)).get(0);
        GuideDetailVO vo = new GuideDetailVO();
        vo.setId(base.getId());
        vo.setTitle(base.getTitle());
        vo.setCoverImage(base.getCoverImage());
        vo.setDestination(base.getDestination());
        vo.setScenicSpotId(base.getScenicSpotId());
        vo.setScenicSpotName(base.getScenicSpotName());
        vo.setDays(base.getDays());
        vo.setSeason(base.getSeason());
        vo.setBudgetLevel(base.getBudgetLevel());
        vo.setBudgetMin(base.getBudgetMin());
        vo.setBudgetMax(base.getBudgetMax());
        vo.setTravelType(base.getTravelType());
        vo.setTimeType(base.getTimeType());
        vo.setSummary(base.getSummary());
        vo.setContent(g.getContent());
        vo.setImages(parseImages(g.getImages()));
        vo.setViews(g.getViews());
        vo.setFavoriteCount(base.getFavoriteCount());
        vo.setCommentCount(base.getCommentCount());
        vo.setStatus(base.getStatus());
        vo.setCreatedAt(base.getCreatedAt());
        vo.setUpdatedAt(g.getUpdatedAt());
        vo.setAuthorId(base.getAuthorId());
        vo.setAuthorNickname(base.getAuthorNickname());
        vo.setTags(base.getTags());
        vo.setFavorited(favorited);

        User author = g.getUserId() == null ? null : userMapper.selectById(g.getUserId());
        vo.setAuthor(author == null ? null
                : new AuthorVO(author.getId(),
                        author.getNickname() != null ? author.getNickname() : author.getUsername(),
                        author.getAvatar()));

        List<RouteNode> nodes = routeNodeMapper.selectList(
                new LambdaQueryWrapper<RouteNode>()
                        .eq(RouteNode::getGuideId, g.getId())
                        .orderByAsc(RouteNode::getSeq)
                        .orderByAsc(RouteNode::getId));
        vo.setRouteNodes(nodes);
        return vo;
    }

    /** 把数据库中的逗号分隔图片串解析为列表 */
    private static List<String> parseImages(String images) {
        List<String> list = new ArrayList<>();
        if (images == null || images.trim().isEmpty()) {
            return list;
        }
        for (String part : images.split(",")) {
            String s = part.trim();
            if (!s.isEmpty()) {
                list.add(s);
            }
        }
        return list;
    }
}
