package com.travelguide.controller;

import com.travelguide.common.PageResult;
import com.travelguide.common.Result;
import com.travelguide.dto.CommentRequest;
import com.travelguide.dto.GuideRequest;
import com.travelguide.dto.ReadRequest;
import com.travelguide.service.CommentService;
import com.travelguide.service.GuideService;
import com.travelguide.vo.CommentVO;
import com.travelguide.vo.GuideDetailVO;
import com.travelguide.vo.GuideVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/guide")
@RequiredArgsConstructor
public class GuideController {

    private final GuideService guideService;
    private final CommentService commentService;

    @GetMapping("/list")
    public Result<PageResult<GuideVO>> list(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String destination,
                                            @RequestParam(required = false) Long scenicSpotId,
                                            @RequestParam(required = false) Long categoryId,
                                            @RequestParam(required = false) Long tagId,
                                            @RequestParam(required = false) String budgetLevel,
                                            @RequestParam(required = false) String timeType,
                                            @RequestParam(required = false) String season,
                                            @RequestParam(required = false) String travelType,
                                            @RequestParam(required = false) Integer days,
                                            @RequestParam(required = false) String sort,
                                            @RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size) {
        return Result.success(guideService.page(keyword, destination, scenicSpotId, categoryId, tagId,
                budgetLevel, timeType, season, travelType, days, sort, page, size));
    }

    @GetMapping("/favorites")
    public Result<PageResult<GuideVO>> favorites(@RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "10") long size) {
        return Result.success(guideService.myFavorites(page, size));
    }

    @GetMapping("/my")
    public Result<PageResult<GuideVO>> myGuides(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size) {
        return Result.success(guideService.myGuides(page, size));
    }

    @GetMapping("/{id}")
    public Result<GuideDetailVO> detail(@PathVariable Long id) {
        return Result.success(guideService.detail(id));
    }

    @PostMapping
    public Result<Long> create(@Valid @RequestBody GuideRequest request) {
        return Result.success(guideService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody GuideRequest request) {
        guideService.update(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        guideService.delete(id);
        return Result.success();
    }

    @PostMapping("/{id}/favorite")
    public Result<Map<String, Object>> favorite(@PathVariable Long id) {
        return Result.success(guideService.favorite(id, true));
    }

    @DeleteMapping("/{id}/favorite")
    public Result<Map<String, Object>> unfavorite(@PathVariable Long id) {
        return Result.success(guideService.favorite(id, false));
    }

    @PostMapping("/{id}/comment")
    public Result<CommentVO> addComment(@PathVariable Long id, @Valid @RequestBody CommentRequest request) {
        return Result.success(commentService.add(id, request));
    }

    @GetMapping("/{id}/comments")
    public Result<PageResult<CommentVO>> comments(@PathVariable Long id,
                                                  @RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size) {
        return Result.success(commentService.page(id, page, size));
    }

    @PostMapping("/{id}/read")
    public Result<Void> recordRead(@PathVariable Long id, @RequestBody(required = false) ReadRequest request) {
        guideService.recordRead(id, request == null ? new ReadRequest() : request);
        return Result.success();
    }
}
