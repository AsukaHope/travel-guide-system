package com.travelguide.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("browse_record")
public class BrowseRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long guideId;
    private Integer duration;
    @TableField("is_full_read")
    private Integer isFullRead;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
