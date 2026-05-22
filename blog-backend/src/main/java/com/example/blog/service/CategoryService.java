package com.example.blog.service;

import com.example.blog.vo.CategoryVO;

import java.util.List;

public interface CategoryService {
    List<CategoryVO> listPublicCategories();
}
