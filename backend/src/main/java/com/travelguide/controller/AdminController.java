package com.travelguide.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travelguide.common.BusinessException;
import com.travelguide.common.PageResult;
import com.travelguide.common.Result;
import com.travelguide.dto.AuditRequest;
import com.travelguide.entity.Comment;
import com.travelguide.entity.Guide;
import com.travelguide.mapper.CommentMapper;
import com.travelguide.mapper.GuideMapper;
import com.travelguide.mapper.ScenicSpotMapper;
import com.travelguide.mapper.UserMapper;
import com.travelguide.security.SecurityUtils;
import com.travelguide.service.CacheService;
import com.travelguide.service.CommentService;
import com.travelguide.service.GuideAssembler;
import com.travelguide.service.RecommendService;
import com.travelguide.vo.AdminStatsVO;
import com.travelguide.vo.CommentVO;
import com.travelguide.vo.GuideVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserMapper userMapper;
    private final GuideMapper guideMapper;
    private final CommentMapper commentMapper;
    private final ScenicSpotMapper scenicSpotMapper;
    private final CommentService commentService;
    private final GuideAssembler guideAssembler;
    private final CacheService cacheService;

    @GetMapping("/guides")
    public Result<PageResult<GuideVO>> guides(@RequestParam(required = false) String status,
                                              @RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size) {
        LambdaQueryWrapper<Guide> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            qw.eq(Guide::getStatus, status);
        }
        qw.orderByDesc(Guide::getCreatedAt).orderByDesc(Guide::getId);
        Page<Guide> result = guideMapper.selectPage(new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100)), qw);
        return Result.success(PageResult.of(guideAssembler.toVOList(result.getRecords()),
                result.getTotal(), result.getCurrent(), result.getSize()));
    }

    @PutMapping("/guide/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @Valid @RequestBody AuditRequest request) {
        Guide guide = guideMapper.selectById(id);
        if (guide == null) {
            throw new BusinessException(404, "攻略不存在");
        }
        if (!"PUBLISHED".equals(request.getStatus()) && !"REJECTED".equals(request.getStatus())) {
            throw new BusinessException(400, "审核状态只能为 PUBLISHED 或 REJECTED");
        }
        guide.setStatus(request.getStatus());
        guideMapper.updateById(guide);
        cacheService.delete(RecommendService.HOT_CACHE_KEY);
        return Result.success();
    }

    @GetMapping("/stats")
    public Result<AdminStatsVO> stats() {
        AdminStatsVO vo = new AdminStatsVO();
        vo.setUserCount(userMapper.selectCount(null));
        vo.setGuideCount(guideMapper.selectCount(null));
        vo.setPendingCount(guideMapper.selectCount(
                new LambdaQueryWrapper<Guide>().eq(Guide::getStatus, "PENDING")));
        vo.setPublishedCount(guideMapper.selectCount(
                new LambdaQueryWrapper<Guide>().eq(Guide::getStatus, "PUBLISHED")));
        vo.setCommentCount(commentMapper.selectCount(null));
        vo.setScenicCount(scenicSpotMapper.selectCount(null));
        return Result.success(vo);
    }

    @GetMapping("/comments")
    public Result<PageResult<CommentVO>> comments(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size) {
        return Result.success(commentService.adminPage(page, size));
    }

    @PutMapping("/comment/{id}/status")
    public Result<Void> commentStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        commentService.changeStatus(id, body.get("status"));
        return Result.success();
    }
}
