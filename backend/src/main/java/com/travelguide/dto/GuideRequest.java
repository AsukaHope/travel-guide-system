package com.travelguide.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class GuideRequest {

    @NotBlank(message = "标题不能为空")
    @Size(max = 150, message = "标题不能超过 150 个字符")
    private String title;

    private String coverImage;
    private String destination;
    private Long scenicSpotId;
    private Integer days;
    private String season;
    private String budgetLevel;
    private Integer budgetMin;
    private Integer budgetMax;
    private String travelType;
    private String timeType;

    @Size(max = 500, message = "摘要不能超过 500 个字符")
    private String summary;

    @NotBlank(message = "攻略正文不能为空")
    private String content;

    private List<Long> tagIds = new ArrayList<>();
    private List<RouteNodeRequest> routeNodes = new ArrayList<>();
}
