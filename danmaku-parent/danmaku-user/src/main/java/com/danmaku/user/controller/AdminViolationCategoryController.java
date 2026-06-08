package com.danmaku.user.controller;

import com.danmaku.common.util.RespResult;
import com.danmaku.user.entity.ViolationCategory;
import com.danmaku.user.service.ViolationCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/violation-category")
public class AdminViolationCategoryController {

    @Autowired
    private ViolationCategoryService violationCategoryService;

    @GetMapping("/list")
    public RespResult<List<ViolationCategory>> getCategoryList() {
        return RespResult.success(violationCategoryService.getCategoryList());
    }

    @GetMapping("/active")
    public RespResult<List<ViolationCategory>> getActiveCategories() {
        return RespResult.success(violationCategoryService.getActiveCategories());
    }

    @PostMapping
    public RespResult<ViolationCategory> createCategory(@RequestBody ViolationCategory category) {
        return RespResult.success(violationCategoryService.createCategory(category));
    }

    @PutMapping("/{id}")
    public RespResult<ViolationCategory> updateCategory(@PathVariable Long id,
                                                         @RequestBody ViolationCategory category) {
        category.setId(id);
        return RespResult.success(violationCategoryService.updateCategory(category));
    }

    @DeleteMapping("/{id}")
    public RespResult<Void> deleteCategory(@PathVariable Long id) {
        violationCategoryService.deleteCategory(id);
        return RespResult.success();
    }
}
