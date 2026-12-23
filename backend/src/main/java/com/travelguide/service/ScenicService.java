package com.travelguide.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travelguide.common.BusinessException;
import com.travelguide.common.PageResult;
import com.travelguide.dto.ScenicRequest;
import com.travelguide.entity.Category;
import com.travelguide.entity.ScenicSpot;
import com.travelguide.entity.ScenicSpotTag;
import com.travelguide.entity.Tag;
import com.travelguide.mapper.CategoryMapper;
import com.travelguide.mapper.ScenicSpotMapper;
import com.travelguide.mapper.ScenicSpotTagMapper;
import com.travelguide.mapper.TagMapper;
import com.travelguide.vo.ScenicVO;
import com.travelguide.vo.TagVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScenicService {

    private final ScenicSpotMapper scenicSpotMapper;
    private final ScenicSpotTagMapper scenicSpotTagMapper;
    private final TagMapper tagMapper;
    private final CategoryMapper categoryMapper;

    public PageResult<ScenicVO> page(String keyword, Long categoryId, String region, Long tagId, long page, long size) {
        Page<ScenicSpot> pageParam = new Page<>(normalizePage(page), normalizeSize(size));
        LambdaQueryWrapper<ScenicSpot> qw = new LambdaQueryWrapper<>();
        qw.eq(ScenicSpot::getStatus, 1);
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(ScenicSpot::getName, keyword)
                    .or().like(ScenicSpot::getSummary, keyword)
                    .or().like(ScenicSpot::getRegion, keyword));
        }
        if (categoryId != null) {
            qw.eq(ScenicSpot::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(region)) {
            qw.like(ScenicSpot::getRegion, region);
        }
        if (tagId != null) {
            List<Long> spotIds = scenicSpotTagMapper.selectList(
                            new LambdaQueryWrapper<ScenicSpotTag>().eq(ScenicSpotTag::getTagId, tagId))
                    .stream().map(ScenicSpotTag::getScenicSpotId).toList();
            if (spotIds.isEmpty()) {
                return PageResult.empty(pageParam.getCurrent(), pageParam.getSize());
            }
            qw.in(ScenicSpot::getId, spotIds);
        }
        qw.orderByDesc(ScenicSpot::getViews).orderByAsc(ScenicSpot::getId);

        Page<ScenicSpot> result = scenicSpotMapper.selectPage(pageParam, qw);
        return PageResult.of(toVOList(result.getRecords()),
                result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Transactional
    public ScenicVO detail(Long id) {
        ScenicSpot spot = scenicSpotMapper.selectById(id);
        if (spot == null) {
            throw new BusinessException(404, "景区不存在");
        }
        spot.setViews((spot.getViews() == null ? 0 : spot.getViews()) + 1);
        scenicSpotMapper.updateById(spot);
        return toVOList(List.of(spot)).get(0);
    }

    @Transactional
    public Long create(ScenicRequest request) {
        ScenicSpot spot = new ScenicSpot();
        applyRequest(spot, request);
        spot.setViews(0);
        spot.setStatus(1);
        scenicSpotMapper.insert(spot);
        saveTags(spot.getId(), request.getTagIds());
        return spot.getId();
    }

    @Transactional
    public void update(Long id, ScenicRequest request) {
        ScenicSpot spot = scenicSpotMapper.selectById(id);
        if (spot == null) {
            throw new BusinessException(404, "景区不存在");
        }
        applyRequest(spot, request);
        scenicSpotMapper.updateById(spot);
        scenicSpotTagMapper.delete(new LambdaQueryWrapper<ScenicSpotTag>()
                .eq(ScenicSpotTag::getScenicSpotId, id));
        saveTags(id, request.getTagIds());
    }

    @Transactional
    public void delete(Long id) {
        ScenicSpot spot = scenicSpotMapper.selectById(id);
        if (spot == null) {
            throw new BusinessException(404, "景区不存在");
        }
        scenicSpotMapper.deleteById(id);
    }

    private void applyRequest(ScenicSpot spot, ScenicRequest request) {
        spot.setName(request.getName().trim());
        spot.setCategoryId(request.getCategoryId());
        spot.setRegion(request.getRegion());
        spot.setSummary(request.getSummary());
        spot.setOpenTime(request.getOpenTime());
        spot.setTicketInfo(request.getTicketInfo());
        spot.setTraffic(request.getTraffic());
        spot.setTips(request.getTips());
        spot.setCoverImage(request.getCoverImage());
    }

    private void saveTags(Long spotId, List<Long> tagIds) {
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
            ScenicSpotTag relation = new ScenicSpotTag();
            relation.setScenicSpotId(spotId);
            relation.setTagId(tagId);
            scenicSpotTagMapper.insert(relation);
        }
    }

    private List<ScenicVO> toVOList(List<ScenicSpot> spots) {
        if (spots == null || spots.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> spotIds = spots.stream().map(ScenicSpot::getId).toList();
        List<ScenicSpotTag> relations = scenicSpotTagMapper.selectList(
                new LambdaQueryWrapper<ScenicSpotTag>().in(ScenicSpotTag::getScenicSpotId, spotIds));
        Map<Long, List<Long>> spotTagIds = new HashMap<>();
        Set<Long> allTagIds = new HashSet<>();
        for (ScenicSpotTag relation : relations) {
            spotTagIds.computeIfAbsent(relation.getScenicSpotId(), k -> new ArrayList<>()).add(relation.getTagId());
            allTagIds.add(relation.getTagId());
        }
        Map<Long, Tag> tagMap = allTagIds.isEmpty() ? Map.of()
                : tagMapper.selectBatchIds(allTagIds).stream()
                        .collect(Collectors.toMap(Tag::getId, t -> t, (a, b) -> a));

        Set<Long> categoryIds = spots.stream().map(ScenicSpot::getCategoryId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> categoryNames = categoryIds.isEmpty() ? Map.of()
                : categoryMapper.selectBatchIds(categoryIds).stream()
                        .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));

        List<ScenicVO> result = new ArrayList<>();
        for (ScenicSpot spot : spots) {
            ScenicVO vo = new ScenicVO();
            vo.setId(spot.getId());
            vo.setName(spot.getName());
            vo.setCategoryId(spot.getCategoryId());
            vo.setCategoryName(spot.getCategoryId() == null ? null : categoryNames.get(spot.getCategoryId()));
            vo.setRegion(spot.getRegion());
            vo.setSummary(spot.getSummary());
            vo.setOpenTime(spot.getOpenTime());
            vo.setTicketInfo(spot.getTicketInfo());
            vo.setTraffic(spot.getTraffic());
            vo.setTips(spot.getTips());
            vo.setCoverImage(spot.getCoverImage());
            vo.setImages(parseImages(spot.getImages()));
            vo.setViews(spot.getViews());
            vo.setStatus(spot.getStatus());
            List<TagVO> tags = new ArrayList<>();
            for (Long tagId : spotTagIds.getOrDefault(spot.getId(), List.of())) {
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
