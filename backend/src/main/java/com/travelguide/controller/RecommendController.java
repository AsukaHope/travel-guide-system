package com.travelguide.controller;

import com.travelguide.common.Result;
import com.travelguide.service.RecommendService;
import com.travelguide.vo.RecommendResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommend")
@RequiredArgsConstructor
public class RecommendController {

    private final RecommendService recommendService;

    @GetMapping("/guides")
    public Result<RecommendResultVO> guides(@RequestParam(defaultValue = "6") int limit) {
        return Result.success(recommendService.recommend(limit));
    }

    @GetMapping("/hot")
    public Result<RecommendResultVO> hot(@RequestParam(defaultValue = "6") int limit) {
        return Result.success(recommendService.hot(limit));
    }
}
