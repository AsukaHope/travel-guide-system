package com.travelguide.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.travelguide.entity.RouteNode;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class GuideDetailVO {
    private Long id;
    private String title;
    private String coverImage;
    /** 攻略相册图片列表 */
    private List<String> images;
    private String destination;
    private Long scenicSpotId;
    private String scenicSpotName;
    private Integer days;
    private String season;
    private String budgetLevel;
    private Integer budgetMin;
    private Integer budgetMax;
    private String travelType;
    private String timeType;
    private String summary;
    private String content;
    private Integer views;
    private Integer favoriteCount;
    private Integer commentCount;
    private String status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    private Long authorId;
    private String authorNickname;
    private AuthorVO author;
    private List<TagVO> tags;
    private List<RouteNode> routeNodes;
    private Boolean favorited;
}
