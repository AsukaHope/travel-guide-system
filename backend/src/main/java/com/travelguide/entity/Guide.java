package com.travelguide.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("guide")
public class Guide {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String coverImage;
    /** 攻略相册：图片 URL 列表（逗号分隔） */
    private String images;
    private String destination;
    private Long scenicSpotId;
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
}
