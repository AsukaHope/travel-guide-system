package com.travelguide.dto;

import lombok.Data;

@Data
public class ReadRequest {
    /** 浏览时长（秒） */
    private Integer duration;
    /** 是否完整阅读 */
    private Integer isFullRead;
}
