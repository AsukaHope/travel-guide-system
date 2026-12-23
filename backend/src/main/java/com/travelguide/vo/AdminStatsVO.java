package com.travelguide.vo;

import lombok.Data;

@Data
public class AdminStatsVO {
    private long userCount;
    private long guideCount;
    private long pendingCount;
    private long publishedCount;
    private long commentCount;
    private long scenicCount;
}
