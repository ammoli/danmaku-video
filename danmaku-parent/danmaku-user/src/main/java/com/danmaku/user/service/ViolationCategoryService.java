package com.danmaku.user.service;

import com.danmaku.user.entity.ViolationCategory;

import java.util.List;

public interface ViolationCategoryService {

    List<ViolationCategory> getActiveCategories();

    List<ViolationCategory> getCategoryList();

    ViolationCategory createCategory(ViolationCategory category);

    ViolationCategory updateCategory(ViolationCategory category);

    void deleteCategory(Long id);
}
