package com.example.blog.controller;

import com.example.blog.common.Result;
import com.example.blog.service.CategoryService;
import com.example.blog.vo.CategoryVO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CategoryControllerTest {

    @Test
    void listPublicCategoriesReturnsSuccessResult() {
        CategoryService categoryService = mock(CategoryService.class);
        CategoryVO categoryVO = new CategoryVO();
        categoryVO.setId(1L);
        categoryVO.setName("Backend");
        when(categoryService.listPublicCategories()).thenReturn(List.of(categoryVO));
        CategoryController controller = new CategoryController(categoryService);

        Result<List<CategoryVO>> result = controller.listPublicCategories();

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).containsExactly(categoryVO);
    }
}
