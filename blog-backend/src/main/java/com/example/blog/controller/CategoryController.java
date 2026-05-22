package com.example.blog.controller;

import com.example.blog.common.Result;
import com.example.blog.service.CategoryService;
import com.example.blog.vo.CategoryVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public Result<List<CategoryVO>> listPublicCategories() {
        return Result.success(categoryService.listPublicCategories());
    }
}
