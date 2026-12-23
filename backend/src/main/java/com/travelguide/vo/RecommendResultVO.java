package com.travelguide.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecommendResultVO {
    /** PERSONALIZED 个性化推荐 / HOT 热门回退 */
    private String strategy;
    /** 推荐理由，展示给用户 */
    private String reason;
    private List<GuideVO> items;
}
