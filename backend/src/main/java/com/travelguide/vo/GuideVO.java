package com.travelguide.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class GuideVO {
    private Long id;
    private String title;
    private String coverImage;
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
    private Integer views;
    private Integer favoriteCount;
    private Integer commentCount;
    private String status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    private Long authorId;
    private String authorNickname;
    private List<TagVO> tags;
}
