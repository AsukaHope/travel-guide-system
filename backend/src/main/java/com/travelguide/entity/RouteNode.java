package com.travelguide.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("route_node")
public class RouteNode {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long guideId;
    private Integer seq;
    private String name;
    private String description;
    private String duration;
    private Integer cost;
    private String tips;
    /** 节点配图 URL */
    private String imageUrl;
    /** 行程第几天（1 开始） */
    private Integer day;
    /** 开始时间（HH:mm），如 07:30 */
    private String startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
