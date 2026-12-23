package com.travelguide.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.travelguide.common.BusinessException;
import com.travelguide.common.Result;
import com.travelguide.entity.Tag;
import com.travelguide.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tag")
@RequiredArgsConstructor
public class TagController {

    private final TagMapper tagMapper;

    @GetMapping("/list")
    public Result<List<Tag>> list() {
        return Result.success(tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getStatus, 1)
                .orderByAsc(Tag::getSort)
                .orderByAsc(Tag::getId)));
    }

    @PostMapping
    public Result<Tag> create(@RequestBody Tag tag) {
        if (!StringUtils.hasText(tag.getName())) {
            throw new BusinessException(400, "标签名称不能为空");
        }
        tag.setId(null);
        if (tag.getSort() == null) {
            tag.setSort(0);
        }
        if (tag.getStatus() == null) {
            tag.setStatus(1);
        }
        tagMapper.insert(tag);
        return Result.success(tag);
    }

    @PutMapping("/{id}")
    public Result<Tag> update(@PathVariable Long id, @RequestBody Tag tag) {
        Tag existed = tagMapper.selectById(id);
        if (existed == null) {
            throw new BusinessException(404, "标签不存在");
        }
        if (StringUtils.hasText(tag.getName())) {
            existed.setName(tag.getName());
        }
        if (tag.getSort() != null) {
            existed.setSort(tag.getSort());
        }
        if (tag.getStatus() != null) {
            existed.setStatus(tag.getStatus());
        }
        tagMapper.updateById(existed);
        return Result.success(existed);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        tagMapper.deleteById(id);
        return Result.success();
    }
}
