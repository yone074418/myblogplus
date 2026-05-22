package com.example.blog.controller;

import com.example.blog.common.PageResult;
import com.example.blog.common.Result;
import com.example.blog.dto.ArticleSaveDTO;
import com.example.blog.security.LoginUser;
import com.example.blog.service.ArticleService;
import com.example.blog.vo.ArticleDetailVO;
import com.example.blog.vo.ArticleVO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminArticleControllerTest {

    @Test
    void pageAdminArticlesReturnsSuccessResult() {
        ArticleService articleService = mock(ArticleService.class);
        ArticleVO articleVO = new ArticleVO();
        articleVO.setId(1L);
        articleVO.setStatus("draft");
        PageResult<ArticleVO> pageResult = new PageResult<>(List.of(articleVO), 1, 1, 10);
        when(articleService.pageAdminArticles(1, 10, "Spring", "draft", 2L)).thenReturn(pageResult);
        AdminArticleController controller = new AdminArticleController(articleService);

        Result<PageResult<ArticleVO>> result = controller.pageAdminArticles(1, 10, "Spring", "draft", 2L);

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isSameAs(pageResult);
    }

    @Test
    void getAdminArticleDetailReturnsSuccessResult() {
        ArticleService articleService = mock(ArticleService.class);
        ArticleDetailVO detailVO = new ArticleDetailVO();
        detailVO.setId(1L);
        detailVO.setStatus("draft");
        when(articleService.getAdminArticleDetail(1L)).thenReturn(detailVO);
        AdminArticleController controller = new AdminArticleController(articleService);

        Result<ArticleDetailVO> result = controller.getAdminArticleDetail(1L);

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isSameAs(detailVO);
    }

    @Test
    void createDraftArticleReturnsSuccessResult() {
        ArticleService articleService = mock(ArticleService.class);
        ArticleSaveDTO saveDTO = new ArticleSaveDTO();
        saveDTO.setTitle("Draft title");
        LoginUser loginUser = new LoginUser(7L, "admin", "admin");
        ArticleDetailVO detailVO = new ArticleDetailVO();
        detailVO.setId(10L);
        detailVO.setStatus("draft");
        when(articleService.createDraftArticle(saveDTO, loginUser)).thenReturn(detailVO);
        AdminArticleController controller = new AdminArticleController(articleService);

        Result<ArticleDetailVO> result = controller.createDraftArticle(saveDTO, loginUser);

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isSameAs(detailVO);
    }

    @Test
    void updateDraftArticleReturnsSuccessResult() {
        ArticleService articleService = mock(ArticleService.class);
        ArticleSaveDTO saveDTO = new ArticleSaveDTO();
        saveDTO.setTitle("Draft title");
        ArticleDetailVO detailVO = new ArticleDetailVO();
        detailVO.setId(10L);
        detailVO.setStatus("draft");
        when(articleService.updateDraftArticle(10L, saveDTO)).thenReturn(detailVO);
        AdminArticleController controller = new AdminArticleController(articleService);

        Result<ArticleDetailVO> result = controller.updateDraftArticle(10L, saveDTO);

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isSameAs(detailVO);
    }

    @Test
    void publishArticleReturnsSuccessResult() {
        ArticleService articleService = mock(ArticleService.class);
        ArticleDetailVO detailVO = new ArticleDetailVO();
        detailVO.setId(10L);
        detailVO.setStatus("published");
        when(articleService.publishArticle(10L)).thenReturn(detailVO);
        AdminArticleController controller = new AdminArticleController(articleService);

        Result<ArticleDetailVO> result = controller.publishArticle(10L);

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isSameAs(detailVO);
    }

    @Test
    void previewAdminArticleReturnsSuccessResult() {
        ArticleService articleService = mock(ArticleService.class);
        ArticleDetailVO detailVO = new ArticleDetailVO();
        detailVO.setId(10L);
        detailVO.setStatus("draft");
        when(articleService.previewAdminArticle(10L)).thenReturn(detailVO);
        AdminArticleController controller = new AdminArticleController(articleService);

        Result<ArticleDetailVO> result = controller.previewAdminArticle(10L);

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isSameAs(detailVO);
    }

    @Test
    void deleteArticleReturnsSuccessResult() {
        ArticleService articleService = mock(ArticleService.class);
        AdminArticleController controller = new AdminArticleController(articleService);

        Result<Void> result = controller.deleteArticle(10L);

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isNull();
    }
}
