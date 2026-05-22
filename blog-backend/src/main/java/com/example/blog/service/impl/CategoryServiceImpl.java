package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.blog.entity.Category;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.service.CategoryService;
import com.example.blog.vo.CategoryVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private static final int STATUS_ENABLED = 1;

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<CategoryVO> listPublicCategories() {
        return categoryMapper.selectList(new QueryWrapper<Category>()
                        .eq("status", STATUS_ENABLED)
                        .orderByAsc("sort_order")
                        .orderByDesc("id"))
                .stream()
                .map(this::toCategoryVO)
                .toList();
    }

    private CategoryVO toCategoryVO(Category category) {
        CategoryVO categoryVO = new CategoryVO();
        categoryVO.setId(category.getId());
        categoryVO.setName(category.getName());
        categoryVO.setDescription(category.getDescription());
        categoryVO.setArticleCount(category.getArticleCount());
        return categoryVO;
    }
}
