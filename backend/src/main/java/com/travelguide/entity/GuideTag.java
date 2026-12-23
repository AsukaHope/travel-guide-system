package com.travelguide.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("guide_tag")
public class GuideTag {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long guideId;
    private Long tagId;
}
