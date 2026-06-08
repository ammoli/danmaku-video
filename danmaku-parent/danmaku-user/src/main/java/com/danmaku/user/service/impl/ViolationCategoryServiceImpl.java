package com.danmaku.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.danmaku.user.entity.ViolationCategory;
import com.danmaku.user.mapper.ViolationCategoryMapper;
import com.danmaku.user.service.ViolationCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ViolationCategoryServiceImpl implements ViolationCategoryService {

    @Autowired
    private ViolationCategoryMapper violationCategoryMapper;

    @Override
    public List<ViolationCategory> getActiveCategories() {
        LambdaQueryWrapper<ViolationCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ViolationCategory::getStatus, 1)
               .orderByAsc(ViolationCategory::getSeverity);
        return violationCategoryMapper.selectList(wrapper);
    }

    @Override
    public List<ViolationCategory> getCategoryList() {
        LambdaQueryWrapper<ViolationCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(ViolationCategory::getSeverity);
        return violationCategoryMapper.selectList(wrapper);
    }

    @Override
    public ViolationCategory createCategory(ViolationCategory category) {
        category.setCreateTime(LocalDateTime.now());
        if (category.getStatus() == null) category.setStatus(1);
        if (category.getSeverity() == null) category.setSeverity(1);
        violationCategoryMapper.insert(category);
        return category;
    }

    @Override
    public ViolationCategory updateCategory(ViolationCategory category) {
        violationCategoryMapper.updateById(category);
        return category;
    }

    @Override
    public void deleteCategory(Long id) {
        violationCategoryMapper.deleteById(id);
    }
}
