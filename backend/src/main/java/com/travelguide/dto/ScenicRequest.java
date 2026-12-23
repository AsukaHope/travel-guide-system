package com.travelguide.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ScenicRequest {

    @NotBlank(message = "景区名称不能为空")
    @Size(max = 100, message = "景区名称不能超过 100 个字符")
    private String name;

    private Long categoryId;
    private String region;
    private String summary;
    private String openTime;
    private String ticketInfo;
    private String traffic;
    private String tips;
    private String coverImage;
    private List<Long> tagIds = new ArrayList<>();
}
