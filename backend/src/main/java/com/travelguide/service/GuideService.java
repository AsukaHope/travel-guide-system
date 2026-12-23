package com.travelguide.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travelguide.common.BusinessException;
import com.travelguide.common.PageResult;
import com.travelguide.dto.GuideRequest;
import com.travelguide.dto.ReadRequest;
import com.travelguide.dto.RouteNodeRequest;
import com.travelguide.entity.BrowseRecord;
import com.travelguide.entity.Favorite;
import com.travelguide.entity.Guide;
import com.travelguide.entity.GuideTag;
import com.travelguide.entity.RouteNode;
import com.travelguide.entity.ScenicSpot;
import com.travelguide.mapper.BrowseRecordMapper;
import com.travelguide.mapper.FavoriteMapper;
import com.travelguide.mapper.GuideMapper;
import com.travelguide.mapper.GuideTagMapper;
import com.travelguide.mapper.RouteNodeMapper;
import com.travelguide.mapper.ScenicSpotMapper;
import com.travelguide.security.LoginUser;
import com.travelguide.security.SecurityUtils;
import com.travelguide.vo.GuideDetailVO;
import com.travelguide.vo.GuideVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GuideService {

    private static final Set<String> BUDGET_LEVELS = Set.of("ECONOMY", "COMFORT", "LUXURY");
    private static final Set<String> TIME_TYPES = Set.of("ONE_DAY", "WEEKEND", "LONG_HOLIDAY");
    private static final Set<String> TRAVEL_TYPES = Set.of("SOLO", "COUPLE", "FAMILY", "FRIENDS");
    private static final Set<String> SEASONS = Set.of("SPRING", "SUMMER", "AUTUMN", "WINTER", "ALL");

    private final GuideMapper guideMapper;
    private final GuideTagMapper guideTagMapper;
    private final RouteNodeMapper routeNodeMapper;
    private final FavoriteMapper favoriteMapper;
    private final BrowseRecordMapper browseRecordMapper;
    private final ScenicSpotMapper scenicSpotMapper;
    private final GuideAssembler guideAssembler;
    private final CacheService cacheService;

    public PageResult<GuideVO> page(String keyword, String destination, Long scenicSpotId, Long categoryId,
                                    Long tagId, String budgetLevel, String timeType, String season,
                                    String travelType, Integer days, String sort, long page, long size) {
        Page<Guide> pageParam = new Page<>(normalizePage(page), normalizeSize(size));
        LambdaQueryWrapper<Guide> qw = new LambdaQueryWrapper<>();
        qw.eq(Guide::getStatus, "PUBLISHED");

        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Guide::getTitle, keyword)
                    .or().like(Guide::getSummary, keyword)
                    .or().like(Guide::getDestination, keyword));
        }
        if (StringUtils.hasText(destination)) {
            qw.like(Guide::getDestination, destination);
        }
        if (scenicSpotId != null) {
            qw.eq(Guide::getScenicSpotId, scenicSpotId);
        }
        if (StringUtils.hasText(budgetLevel)) {
            qw.eq(Guide::getBudgetLevel, budgetLevel);
        }
        if (StringUtils.hasText(timeType)) {
            qw.eq(Guide::getTimeType, timeType);
        }
        if (StringUtils.hasText(season)) {
            qw.eq(Guide::getSeason, season);
        }
        if (StringUtils.hasText(travelType)) {
            qw.eq(Guide::getTravelType, travelType);
        }
        if (days != null) {
            qw.eq(Guide::getDays, days);
        }
        if (categoryId != null) {
            List<Long> spotIds = scenicSpotMapper.selectList(
                            new LambdaQueryWrapper<ScenicSpot>().eq(ScenicSpot::getCategoryId, categoryId))
                    .stream().map(ScenicSpot::getId).toList();
            if (spotIds.isEmpty()) {
                return PageResult.empty(pageParam.getCurrent(), pageParam.getSize());
            }
            qw.in(Guide::getScenicSpotId, spotIds);
        }
        if (tagId != null) {
            List<Long> guideIds = guideTagMapper.selectList(
                            new LambdaQueryWrapper<GuideTag>().eq(GuideTag::getTagId, tagId))
                    .stream().map(GuideTag::getGuideId).toList();
            if (guideIds.isEmpty()) {
                return PageResult.empty(pageParam.getCurrent(), pageParam.getSize());
            }
            qw.in(Guide::getId, guideIds);
        }

        if ("hot".equalsIgnoreCase(sort)) {
            qw.orderByDesc(Guide::getViews);
        } else if ("favorites".equalsIgnoreCase(sort)) {
            qw.orderByDesc(Guide::getFavoriteCount);
        } else {
            qw.orderByDesc(Guide::getCreatedAt);
        }
        qw.orderByDesc(Guide::getId);

        Page<Guide> result = guideMapper.selectPage(pageParam, qw);
        List<GuideVO> records = guideAssembler.toVOList(result.getRecords());
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Transactional
    public GuideDetailVO detail(Long id) {
        Guide guide = guideMapper.selectById(id);
        if (guide == null) {
            throw new BusinessException(404, "攻略不存在");
        }
        Long userId = SecurityUtils.getUserId();
        boolean isOwnerOrAdmin = userId != null
                && (Objects.equals(userId, guide.getUserId()) || SecurityUtils.isAdmin());
        if (!"PUBLISHED".equals(guide.getStatus()) && !isOwnerOrAdmin) {
            throw new BusinessException(404, "攻略不存在或尚未发布");
        }

        // 浏览量 +1
        guide.setViews((guide.getViews() == null ? 0 : guide.getViews()) + 1);
        guideMapper.updateById(guide);

        boolean favorited = false;
        if (userId != null) {
            favorited = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                    .eq(Favorite::getUserId, userId)
                    .eq(Favorite::getGuideId, id)) > 0;
            // 记录一次基础浏览行为（隐式反馈，后续由 /read 补全时长与完整阅读标记）
            BrowseRecord record = new BrowseRecord();
            record.setUserId(userId);
            record.setGuideId(id);
            record.setDuration(0);
            record.setIsFullRead(0);
            browseRecordMapper.insert(record);
        }
        return guideAssembler.toDetail(guide, favorited);
    }

    @Transactional
    public Long create(GuideRequest request) {
        Long userId = SecurityUtils.requireLogin().getId();
        validateRequest(request);
        Guide guide = new Guide();
        applyRequest(guide, request);
        guide.setUserId(userId);
        guide.setViews(0);
        guide.setFavoriteCount(0);
        guide.setCommentCount(0);
        guide.setStatus("PENDING");
        guideMapper.insert(guide);
        saveTags(guide.getId(), request.getTagIds());
        saveNodes(guide.getId(), request.getRouteNodes());
        cacheService.delete(RecommendService.HOT_CACHE_KEY);
        return guide.getId();
    }

    @Transactional
    public void update(Long id, GuideRequest request) {
        LoginUser loginUser = SecurityUtils.requireLogin();
        Guide guide = guideMapper.selectById(id);
        if (guide == null) {
            throw new BusinessException(404, "攻略不存在");
        }
        if (!Objects.equals(loginUser.getId(), guide.getUserId()) && !"ADMIN".equals(loginUser.getRole())) {
            throw new BusinessException(403, "无权编辑该攻略");
        }
        validateRequest(request);
        applyRequest(guide, request);
        // 作者编辑已发布/已驳回的攻略后重新进入待审核；管理员编辑不改变审核状态
        if (!"ADMIN".equals(loginUser.getRole())
                && ("PUBLISHED".equals(guide.getStatus()) || "REJECTED".equals(guide.getStatus()))) {
            guide.setStatus("PENDING");
        }
        guideMapper.updateById(guide);
        guideTagMapper.delete(new LambdaQueryWrapper<GuideTag>().eq(GuideTag::getGuideId, id));
        saveTags(id, request.getTagIds());
        routeNodeMapper.delete(new LambdaQueryWrapper<RouteNode>().eq(RouteNode::getGuideId, id));
        saveNodes(id, request.getRouteNodes());
        cacheService.delete(RecommendService.HOT_CACHE_KEY);
    }

    @Transactional
    public void delete(Long id) {
        LoginUser loginUser = SecurityUtils.requireLogin();
        Guide guide = guideMapper.selectById(id);
        if (guide == null) {
            throw new BusinessException(404, "攻略不存在");
        }
        if (!Objects.equals(loginUser.getId(), guide.getUserId()) && !"ADMIN".equals(loginUser.getRole())) {
            throw new BusinessException(403, "无权删除该攻略");
        }
        // 关联表通过外键 ON DELETE CASCADE 自动清理
        guideMapper.deleteById(id);
        cacheService.delete(RecommendService.HOT_CACHE_KEY);
    }

    @Transactional
    public Map<String, Object> favorite(Long guideId, boolean add) {
        Long userId = SecurityUtils.requireLogin().getId();
        Guide guide = guideMapper.selectById(guideId);
        if (guide == null) {
            throw new BusinessException(404, "攻略不存在");
        }
        Long existed = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getGuideId, guideId));
        if (add) {
            if (existed == null || existed == 0) {
                Favorite favorite = new Favorite();
                favorite.setUserId(userId);
                favorite.setGuideId(guideId);
                favoriteMapper.insert(favorite);
            }
        } else {
            favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                    .eq(Favorite::getUserId, userId)
                    .eq(Favorite::getGuideId, guideId));
        }
        long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getGuideId, guideId));
        guide.setFavoriteCount((int) count);
        guideMapper.updateById(guide);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("favorited", add);
        result.put("favoriteCount", count);
        return result;
    }

    public PageResult<GuideVO> myFavorites(long page, long size) {
        Long userId = SecurityUtils.requireLogin().getId();
        Page<Favorite> pageParam = new Page<>(normalizePage(page), normalizeSize(size));
        Page<Favorite> favoritePage = favoriteMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .orderByDesc(Favorite::getCreatedAt)
                        .orderByDesc(Favorite::getId));
        List<Long> guideIds = favoritePage.getRecords().stream().map(Favorite::getGuideId).toList();
        if (guideIds.isEmpty()) {
            return PageResult.empty(favoritePage.getCurrent(), favoritePage.getSize());
        }
        Map<Long, Guide> guideMap = guideMapper.selectBatchIds(guideIds).stream()
                .collect(Collectors.toMap(Guide::getId, Function.identity(), (a, b) -> a));
        List<Guide> ordered = guideIds.stream().map(guideMap::get).filter(Objects::nonNull).toList();
        return PageResult.of(guideAssembler.toVOList(ordered),
                favoritePage.getTotal(), favoritePage.getCurrent(), favoritePage.getSize());
    }

    public PageResult<GuideVO> myGuides(long page, long size) {
        Long userId = SecurityUtils.requireLogin().getId();
        Page<Guide> pageParam = new Page<>(normalizePage(page), normalizeSize(size));
        Page<Guide> result = guideMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Guide>()
                        .eq(Guide::getUserId, userId)
                        .orderByDesc(Guide::getCreatedAt)
                        .orderByDesc(Guide::getId));
        return PageResult.of(guideAssembler.toVOList(result.getRecords()),
                result.getTotal(), result.getCurrent(), result.getSize());
    }

    /**
     * 上报浏览行为：更新该用户对该攻略最近一条浏览记录的时长与完整阅读标记。
     */
    @Transactional
    public void recordRead(Long guideId, ReadRequest request) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return;
        }
        Guide guide = guideMapper.selectById(guideId);
        if (guide == null) {
            return;
        }
        int duration = request.getDuration() == null ? 0 : Math.max(0, request.getDuration());
        int fullRead = (request.getIsFullRead() != null && request.getIsFullRead() == 1) ? 1 : 0;

        List<BrowseRecord> latest = browseRecordMapper.selectList(
                new LambdaQueryWrapper<BrowseRecord>()
                        .eq(BrowseRecord::getUserId, userId)
                        .eq(BrowseRecord::getGuideId, guideId)
                        .orderByDesc(BrowseRecord::getId)
                        .last("LIMIT 1"));
        if (latest.isEmpty()) {
            BrowseRecord record = new BrowseRecord();
            record.setUserId(userId);
            record.setGuideId(guideId);
            record.setDuration(duration);
            record.setIsFullRead(fullRead);
            browseRecordMapper.insert(record);
        } else {
            BrowseRecord record = latest.get(0);
            record.setDuration(Math.max(record.getDuration() == null ? 0 : record.getDuration(), duration));
            record.setIsFullRead(Math.max(record.getIsFullRead() == null ? 0 : record.getIsFullRead(), fullRead));
            browseRecordMapper.updateById(record);
        }
    }

    // ------------------------- 内部方法 -------------------------

    private void validateRequest(GuideRequest request) {
        if (StringUtils.hasText(request.getSeason()) && !SEASONS.contains(request.getSeason())) {
            throw new BusinessException(400, "季节取值不合法");
        }
        if (StringUtils.hasText(request.getBudgetLevel()) && !BUDGET_LEVELS.contains(request.getBudgetLevel())) {
            throw new BusinessException(400, "价位取值不合法");
        }
        if (StringUtils.hasText(request.getTimeType()) && !TIME_TYPES.contains(request.getTimeType())) {
            throw new BusinessException(400, "时间段取值不合法");
        }
        if (StringUtils.hasText(request.getTravelType()) && !TRAVEL_TYPES.contains(request.getTravelType())) {
            throw new BusinessException(400, "出行类型取值不合法");
        }
        if (request.getDays() != null && (request.getDays() < 1 || request.getDays() > 60)) {
            throw new BusinessException(400, "行程天数需在 1-60 天之间");
        }
        if (request.getBudgetMin() != null && request.getBudgetMin() < 0) {
            throw new BusinessException(400, "预算不能为负数");
        }
        if (request.getBudgetMax() != null && request.getBudgetMax() < 0) {
            throw new BusinessException(400, "预算不能为负数");
        }
        if (request.getBudgetMin() != null && request.getBudgetMax() != null
                && request.getBudgetMin() > request.getBudgetMax()) {
            throw new BusinessException(400, "预算下限不能大于预算上限");
        }
    }

    private void applyRequest(Guide guide, GuideRequest request) {
        guide.setTitle(request.getTitle().trim());
        guide.setCoverImage(request.getCoverImage());
        guide.setDestination(request.getDestination());
        guide.setScenicSpotId(request.getScenicSpotId());
        guide.setDays(request.getDays());
        guide.setSeason(blankToNull(request.getSeason()));
        guide.setBudgetLevel(blankToNull(request.getBudgetLevel()));
        guide.setBudgetMin(request.getBudgetMin());
        guide.setBudgetMax(request.getBudgetMax());
        guide.setTravelType(blankToNull(request.getTravelType()));
        guide.setTimeType(blankToNull(request.getTimeType()));
        guide.setSummary(request.getSummary());
        guide.setContent(request.getContent());
    }

    private void saveTags(Long guideId, List<Long> tagIds) {
        if (tagIds == null) {
            return;
        }
        Set<Long> distinct = new LinkedHashSet<>();
        for (Long tagId : tagIds) {
            if (tagId != null) {
                distinct.add(tagId);
            }
        }
        for (Long tagId : distinct) {
            GuideTag guideTag = new GuideTag();
            guideTag.setGuideId(guideId);
            guideTag.setTagId(tagId);
            guideTagMapper.insert(guideTag);
        }
    }

    private void saveNodes(Long guideId, List<RouteNodeRequest> nodes) {
        if (nodes == null) {
            return;
        }
        int index = 1;
        for (RouteNodeRequest nodeRequest : nodes) {
            if (!StringUtils.hasText(nodeRequest.getName())) {
                continue;
            }
            RouteNode node = new RouteNode();
            node.setGuideId(guideId);
            node.setSeq(nodeRequest.getSeq() == null ? index : nodeRequest.getSeq());
            node.setName(nodeRequest.getName());
            node.setDescription(nodeRequest.getDescription());
            node.setDuration(nodeRequest.getDuration());
            node.setCost(nodeRequest.getCost());
            node.setTips(nodeRequest.getTips());
            routeNodeMapper.insert(node);
            index++;
        }
    }

    private static String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private static long normalizePage(long page) {
        return page < 1 ? 1 : page;
    }

    private static long normalizeSize(long size) {
        if (size < 1) {
            return 10;
        }
        return Math.min(size, 100);
    }
}
