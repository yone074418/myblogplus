package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.example.blog.entity.Category;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.vo.CategoryVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryMapper categoryMapper;

    @Test
    void listPublicCategoriesReturnsEnabledCategoriesAsVOs() {
        CategoryServiceImpl categoryService = new CategoryServiceImpl(categoryMapper);
        when(categoryMapper.selectList(any(Wrapper.class))).thenReturn(List.of(
                category(2L, "Backend", "Java and Spring", 3L, 1, 10),
                category(1L, "Life", "Notes", 1L, 1, 20)
        ));

        List<CategoryVO> result = categoryService.listPublicCategories();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(CategoryVO::getId).containsExactly(2L, 1L);
        assertThat(result).extracting(CategoryVO::getName).containsExactly("Backend", "Life");
        assertThat(result).extracting(CategoryVO::getDescription).containsExactly("Java and Spring", "Notes");
        assertThat(result).extracting(CategoryVO::getArticleCount).containsExactly(3L, 1L);
    }

    @Test
    void listPublicCategoriesQueriesEnabledRowsWithRequiredOrder() {
        CategoryServiceImpl categoryService = new CategoryServiceImpl(categoryMapper);
        when(categoryMapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        categoryService.listPublicCategories();

        ArgumentCaptor<Wrapper<Category>> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(categoryMapper).selectList(wrapperCaptor.capture());
        String sqlSegment = wrapperCaptor.getValue().getSqlSegment();
        assertThat(sqlSegment).contains("status");
        assertThat(sqlSegment).contains("sort_order ASC");
        assertThat(sqlSegment).contains("id DESC");
    }

    private Category category(Long id, String name, String description, Long articleCount, Integer status, Integer sortOrder) {
        Category category = new Category();
        category.setId(id);
        category.setName(name);
        category.setDescription(description);
        category.setArticleCount(articleCount);
        category.setStatus(status);
        category.setSortOrder(sortOrder);
        return category;
    }
}
