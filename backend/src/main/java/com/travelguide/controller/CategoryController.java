package com.travelguide.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.travelguide.common.BusinessException;
import com.travelguide.common.Result;
import com.travelguide.entity.Category;
import com.travelguide.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryMapper categoryMapper;

    @GetMapping("/list")
    public Result<List<Category>> list(@RequestParam(required = false) String type) {
        LambdaQueryWrapper<Category> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(type)) {
            qw.eq(Category::getType, type);
        }
        qw.eq(Category::getStatus, 1)
                .orderByAsc(Category::getType)
                .orderByAsc(Category::getSort)
                .orderByAsc(Category::getId);
        return Result.success(categoryMapper.selectList(qw));
    }

    @PostMapping
    public Result<Category> create(@RequestBody Category category) {
        if (!StringUtils.hasText(category.getName()) || !StringUtils.hasText(category.getType())) {
            throw new BusinessException(400, "分类名称和分类维度不能为空");
        }
        category.setId(null);
        if (category.getSort() == null) {
            category.setSort(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        categoryMapper.insert(category);
        return Result.success(category);
    }

    @PutMapping("/{id}")
    public Result<Category> update(@PathVariable Long id, @RequestBody Category category) {
        Category existed = categoryMapper.selectById(id);
        if (existed == null) {
            throw new BusinessException(404, "分类不存在");
        }
        if (StringUtils.hasText(category.getName())) {
            existed.setName(category.getName());
        }
        if (StringUtils.hasText(category.getType())) {
            existed.setType(category.getType());
        }
        if (category.getSort() != null) {
            existed.setSort(category.getSort());
        }
        if (category.getStatus() != null) {
            existed.setStatus(category.getStatus());
        }
        categoryMapper.updateById(existed);
        return Result.success(existed);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryMapper.deleteById(id);
        return Result.success();
    }
}
