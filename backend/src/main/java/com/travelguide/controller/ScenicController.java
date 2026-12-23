package com.travelguide.controller;

import com.travelguide.common.PageResult;
import com.travelguide.common.Result;
import com.travelguide.dto.ScenicRequest;
import com.travelguide.service.ScenicService;
import com.travelguide.vo.ScenicVO;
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

@RestController
@RequestMapping("/api/scenic")
@RequiredArgsConstructor
public class ScenicController {

    private final ScenicService scenicService;

    @GetMapping("/list")
    public Result<PageResult<ScenicVO>> list(@RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) Long categoryId,
                                             @RequestParam(required = false) String region,
                                             @RequestParam(required = false) Long tagId,
                                             @RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size) {
        return Result.success(scenicService.page(keyword, categoryId, region, tagId, page, size));
    }

    @GetMapping("/{id}")
    public Result<ScenicVO> detail(@PathVariable Long id) {
        return Result.success(scenicService.detail(id));
    }

    @PostMapping
    public Result<Long> create(@Valid @RequestBody ScenicRequest request) {
        return Result.success(scenicService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ScenicRequest request) {
        scenicService.update(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        scenicService.delete(id);
        return Result.success();
    }
}
