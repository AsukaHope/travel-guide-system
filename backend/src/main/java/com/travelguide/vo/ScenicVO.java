package com.travelguide.vo;

import lombok.Data;

import java.util.List;

@Data
public class ScenicVO {
    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;
    private String region;
    private String summary;
    private String openTime;
    private String ticketInfo;
    private String traffic;
    private String tips;
    private String coverImage;
    /** 景区相册图片列表 */
    private List<String> images;
    private Integer views;
    private Integer status;
    private List<TagVO> tags;
}
