package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.ErrorCode;
import com.example.blog.common.PageResult;
import com.example.blog.entity.Article;
import com.example.blog.entity.ArticleTag;
import com.example.blog.entity.Category;
import com.example.blog.entity.Tag;
import com.example.blog.exception.BusinessException;
import com.example.blog.mapper.ArticleMapper;
import com.example.blog.mapper.ArticleTagMapper;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.mapper.TagMapper;
import com.example.blog.vo.ArticleDetailVO;
import com.example.blog.vo.ArticleVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleServiceImplTest {

    @Mock
    private ArticleMapper articleMapper;

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private TagMapper tagMapper;

    @Mock
    private ArticleTagMapper articleTagMapper;

    @Test
    void pagePublicArticlesReturnsPublishedArticlesWithCategoryAndTags() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        Article article = publishedArticle(1L, 2L);
        Page<Article> page = new Page<>(1, 10);
        page.setRecords(List.of(article));
        page.setTotal(1);
        when(articleMapper.selectPage(any(Page.class), any(Wrapper.class))).thenReturn(page);
        when(categoryMapper.selectBatchIds(any())).thenReturn(List.of(category(2L, "Backend")));
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of(articleTag(1L, 3L)));
        when(tagMapper.selectBatchIds(any())).thenReturn(List.of(tag(3L, "Spring Boot")));

        PageResult<ArticleVO> result = articleService.pagePublicArticles(1, 10, "Spring", 2L, null);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getPageNum()).isEqualTo(1);
        assertThat(result.getPageSize()).isEqualTo(10);
        assertThat(result.getList()).hasSize(1);
        ArticleVO vo = result.getList().get(0);
        assertThat(vo.getId()).isEqualTo(1L);
        assertThat(vo.getStatus()).isEqualTo("published");
        assertThat(vo.getCategoryName()).isEqualTo("Backend");
        assertThat(vo.getTags()).extracting("name").containsExactly("Spring Boot");
    }

    @Test
    void pagePublicArticlesReturnsEmptyWhenTagHasNoPublishedArticles() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        PageResult<ArticleVO> result = articleService.pagePublicArticles(1, 10, null, null, 99L);

        assertThat(result.getTotal()).isZero();
        assertThat(result.getList()).isEmpty();
    }

    @Test
    void getPublicArticleDetailReturnsPublishedArticleDetail() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        Article article = publishedArticle(1L, 2L);
        article.setContentMd("# Hello");
        when(articleMapper.selectById(1L)).thenReturn(article);
        when(categoryMapper.selectById(2L)).thenReturn(category(2L, "Backend"));
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of(articleTag(1L, 3L)));
        when(tagMapper.selectBatchIds(any())).thenReturn(List.of(tag(3L, "Spring Boot")));

        ArticleDetailVO detail = articleService.getPublicArticleDetail(1L);

        assertThat(detail.getId()).isEqualTo(1L);
        assertThat(detail.getContentMd()).isEqualTo("# Hello");
        assertThat(detail.getCategoryName()).isEqualTo("Backend");
        assertThat(detail.getTags()).extracting("name").containsExactly("Spring Boot");
    }

    @Test
    void getPublicArticleDetailRejectsDraftArticle() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        Article article = publishedArticle(1L, 2L);
        article.setStatus("draft");
        when(articleMapper.selectById(1L)).thenReturn(article);

        assertThatThrownBy(() -> articleService.getPublicArticleDetail(1L))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND));
    }

    private Article publishedArticle(Long id, Long categoryId) {
        Article article = new Article();
        article.setId(id);
        article.setCategoryId(categoryId);
        article.setTitle("Spring Boot Guide");
        article.setSummary("summary");
        article.setCoverImage("/cover.png");
        article.setStatus("published");
        article.setViewCount(12L);
        article.setPublishedAt(LocalDateTime.of(2026, 5, 20, 10, 0));
        return article;
    }

    private Category category(Long id, String name) {
        Category category = new Category();
        category.setId(id);
        category.setName(name);
        return category;
    }

    private Tag tag(Long id, String name) {
        Tag tag = new Tag();
        tag.setId(id);
        tag.setName(name);
        tag.setColor("#409eff");
        return tag;
    }

    private ArticleTag articleTag(Long articleId, Long tagId) {
        ArticleTag articleTag = new ArticleTag();
        articleTag.setArticleId(articleId);
        articleTag.setTagId(tagId);
        return articleTag;
    }
}
