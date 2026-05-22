package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.ErrorCode;
import com.example.blog.common.PageResult;
import com.example.blog.dto.ArticleSaveDTO;
import com.example.blog.entity.Article;
import com.example.blog.entity.ArticleTag;
import com.example.blog.entity.Category;
import com.example.blog.entity.Tag;
import com.example.blog.exception.BusinessException;
import com.example.blog.mapper.ArticleMapper;
import com.example.blog.mapper.ArticleTagMapper;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.mapper.TagMapper;
import com.example.blog.security.LoginUser;
import com.example.blog.vo.ArticleDetailVO;
import com.example.blog.vo.ArticleVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"rawtypes", "unchecked"})
class AdminArticleServiceImplTest {

    @Mock
    private ArticleMapper articleMapper;

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private TagMapper tagMapper;

    @Mock
    private ArticleTagMapper articleTagMapper;

    @Test
    void pageAdminArticlesReturnsArticlesWithAnyStatus() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        Article draft = article(1L, 2L, "draft");
        Article published = article(2L, 2L, "published");
        Page<Article> page = new Page<>(1, 10);
        page.setRecords(List.of(draft, published));
        page.setTotal(2);
        when(articleMapper.selectPage(any(Page.class), any(Wrapper.class))).thenReturn(page);
        when(categoryMapper.selectBatchIds(any())).thenReturn(List.of(category(2L, "Backend")));
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of(articleTag(1L, 3L), articleTag(2L, 3L)));
        when(tagMapper.selectBatchIds(any())).thenReturn(List.of(tag(3L, "Spring Boot")));

        PageResult<ArticleVO> result = articleService.pageAdminArticles(1, 10, null, null, null);

        assertThat(result.getTotal()).isEqualTo(2);
        assertThat(result.getList()).extracting(ArticleVO::getStatus).containsExactly("draft", "published");
        assertThat(result.getList()).extracting(ArticleVO::getCategoryName).containsExactly("Backend", "Backend");
        assertThat(result.getList().get(0).getTags()).extracting("name").containsExactly("Spring Boot");
    }

    @Test
    void pageAdminArticlesSupportsStatusKeywordAndCategoryFilter() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        Page<Article> page = new Page<>(2, 5);
        page.setRecords(List.of(article(1L, 2L, "hidden")));
        page.setTotal(1);
        ArgumentCaptor<Page<Article>> pageCaptor = ArgumentCaptor.forClass(Page.class);
        ArgumentCaptor<Wrapper<Article>> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        when(articleMapper.selectPage(pageCaptor.capture(), wrapperCaptor.capture())).thenReturn(page);
        when(categoryMapper.selectBatchIds(any())).thenReturn(List.of(category(2L, "Backend")));
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        PageResult<ArticleVO> result = articleService.pageAdminArticles(2, 5, "Spring", "hidden", 2L);

        assertThat(result.getPageNum()).isEqualTo(2);
        assertThat(result.getPageSize()).isEqualTo(5);
        assertThat(result.getList()).extracting(ArticleVO::getStatus).containsExactly("hidden");
        assertThat(pageCaptor.getValue().getCurrent()).isEqualTo(2);
        assertThat(pageCaptor.getValue().getSize()).isEqualTo(5);
        assertThat(wrapperCaptor.getValue()).isNotNull();
    }

    @Test
    void getAdminArticleDetailReturnsDraftArticle() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        Article article = article(1L, 2L, "draft");
        article.setContentMd("# Draft");
        when(articleMapper.selectById(1L)).thenReturn(article);
        when(categoryMapper.selectById(2L)).thenReturn(category(2L, "Backend"));
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of(articleTag(1L, 3L)));
        when(tagMapper.selectBatchIds(any())).thenReturn(List.of(tag(3L, "Spring Boot")));

        ArticleDetailVO detail = articleService.getAdminArticleDetail(1L);

        assertThat(detail.getId()).isEqualTo(1L);
        assertThat(detail.getStatus()).isEqualTo("draft");
        assertThat(detail.getContentMd()).isEqualTo("# Draft");
        assertThat(detail.getCategoryName()).isEqualTo("Backend");
        assertThat(detail.getTags()).extracting("name").containsExactly("Spring Boot");
    }

    @Test
    void getAdminArticleDetailThrowsNotFoundWhenMissing() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        when(articleMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> articleService.getAdminArticleDetail(99L))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND));
    }

    @Test
    void createDraftArticleReturnsDraftDetail() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        ArticleSaveDTO saveDTO = articleSaveDTO();
        LoginUser loginUser = new LoginUser(7L, "admin", "admin");
        doAnswer(invocation -> {
            Article article = invocation.getArgument(0);
            article.setId(10L);
            return 1;
        }).when(articleMapper).insert(any(Article.class));
        when(categoryMapper.selectById(2L)).thenReturn(category(2L, "Backend"));
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of(articleTag(10L, 3L)));
        when(tagMapper.selectBatchIds(any())).thenReturn(List.of(tag(3L, "Spring Boot")));

        ArticleDetailVO detail = articleService.createDraftArticle(saveDTO, loginUser);

        assertThat(detail.getId()).isEqualTo(10L);
        assertThat(detail.getStatus()).isEqualTo("draft");
        assertThat(detail.getContentMd()).isEqualTo("# Draft");
        assertThat(detail.getCategoryName()).isEqualTo("Backend");
        assertThat(detail.getTags()).extracting("name").containsExactly("Spring Boot");
    }

    @Test
    void createDraftArticleAllowsEmptyTitleAndContent() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        ArticleSaveDTO saveDTO = new ArticleSaveDTO();
        saveDTO.setTitle("");
        saveDTO.setContentMd("");
        LoginUser loginUser = new LoginUser(7L, "admin", "admin");
        ArgumentCaptor<Article> articleCaptor = ArgumentCaptor.forClass(Article.class);
        doAnswer(invocation -> {
            Article article = invocation.getArgument(0);
            article.setId(11L);
            return 1;
        }).when(articleMapper).insert(articleCaptor.capture());
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        ArticleDetailVO detail = articleService.createDraftArticle(saveDTO, loginUser);

        assertThat(articleCaptor.getValue().getTitle()).isEmpty();
        assertThat(articleCaptor.getValue().getContentMd()).isEmpty();
        assertThat(detail.getTitle()).isEmpty();
        assertThat(detail.getContentMd()).isEmpty();
        assertThat(detail.getStatus()).isEqualTo("draft");
    }

    @Test
    void createDraftArticleSavesTagRelationsWhenTagIdsProvided() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        ArticleSaveDTO saveDTO = articleSaveDTO();
        saveDTO.setTagIds(List.of(3L, 4L));
        LoginUser loginUser = new LoginUser(7L, "admin", "admin");
        doAnswer(invocation -> {
            Article article = invocation.getArgument(0);
            article.setId(12L);
            return 1;
        }).when(articleMapper).insert(any(Article.class));
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of(articleTag(12L, 3L), articleTag(12L, 4L)));
        when(tagMapper.selectBatchIds(any())).thenReturn(List.of(tag(3L, "Spring Boot"), tag(4L, "MyBatis Plus")));
        ArgumentCaptor<ArticleTag> articleTagCaptor = ArgumentCaptor.forClass(ArticleTag.class);

        ArticleDetailVO detail = articleService.createDraftArticle(saveDTO, loginUser);

        verify(articleTagMapper, times(2)).insert(articleTagCaptor.capture());
        assertThat(articleTagCaptor.getAllValues())
                .extracting(ArticleTag::getArticleId, ArticleTag::getTagId)
                .containsExactly(tuple(12L, 3L), tuple(12L, 4L));
        assertThat(articleTagCaptor.getAllValues()).allSatisfy(articleTag ->
                assertThat(articleTag.getCreatedAt()).isNotNull());
        assertThat(detail.getTags()).extracting("name").containsExactly("Spring Boot", "MyBatis Plus");
    }

    @Test
    void createDraftArticleSkipsTagRelationsWhenTagIdsEmpty() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        ArticleSaveDTO saveDTO = articleSaveDTO();
        saveDTO.setTagIds(List.of());
        LoginUser loginUser = new LoginUser(7L, "admin", "admin");
        doAnswer(invocation -> {
            Article article = invocation.getArgument(0);
            article.setId(13L);
            return 1;
        }).when(articleMapper).insert(any(Article.class));
        when(categoryMapper.selectById(2L)).thenReturn(category(2L, "Backend"));
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        ArticleDetailVO detail = articleService.createDraftArticle(saveDTO, loginUser);

        verify(articleTagMapper, never()).insert(any(ArticleTag.class));
        assertThat(detail.getTags()).isEmpty();
        assertThat(detail.getStatus()).isEqualTo("draft");
    }

    @Test
    void updateDraftArticleReturnsDraftDetail() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        Article article = article(20L, 2L, "published");
        article.setAuthorId(7L);
        article.setCreatedAt(LocalDateTime.of(2026, 5, 1, 10, 0));
        article.setPublishedAt(LocalDateTime.of(2026, 5, 20, 10, 0));
        ArticleSaveDTO saveDTO = articleSaveDTO();
        saveDTO.setTitle("Updated draft");
        saveDTO.setContentMd("# Updated");
        when(articleMapper.selectById(20L)).thenReturn(article);
        when(categoryMapper.selectById(2L)).thenReturn(category(2L, "Backend"));
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of(articleTag(20L, 3L)));
        when(tagMapper.selectBatchIds(any())).thenReturn(List.of(tag(3L, "Spring Boot")));
        ArgumentCaptor<Article> articleCaptor = ArgumentCaptor.forClass(Article.class);

        ArticleDetailVO detail = articleService.updateDraftArticle(20L, saveDTO);

        verify(articleMapper).updateById(articleCaptor.capture());
        assertThat(articleCaptor.getValue().getId()).isEqualTo(20L);
        assertThat(articleCaptor.getValue().getAuthorId()).isEqualTo(7L);
        assertThat(articleCaptor.getValue().getStatus()).isEqualTo("draft");
        assertThat(articleCaptor.getValue().getPublishedAt()).isNull();
        assertThat(articleCaptor.getValue().getCreatedAt()).isEqualTo(LocalDateTime.of(2026, 5, 1, 10, 0));
        assertThat(articleCaptor.getValue().getUpdatedAt()).isNotNull();
        assertThat(detail.getStatus()).isEqualTo("draft");
        assertThat(detail.getTitle()).isEqualTo("Updated draft");
        assertThat(detail.getContentMd()).isEqualTo("# Updated");
    }

    @Test
    void updateDraftArticleAllowsEmptyTitleAndContent() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        Article article = article(21L, 2L, "published");
        ArticleSaveDTO saveDTO = articleSaveDTO();
        saveDTO.setTitle("");
        saveDTO.setContentMd("");
        saveDTO.setTagIds(List.of());
        when(articleMapper.selectById(21L)).thenReturn(article);
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        ArticleDetailVO detail = articleService.updateDraftArticle(21L, saveDTO);

        assertThat(detail.getTitle()).isEmpty();
        assertThat(detail.getContentMd()).isEmpty();
        assertThat(detail.getStatus()).isEqualTo("draft");
    }

    @Test
    void updateDraftArticleReplacesTagRelationsWhenTagIdsProvided() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        Article article = article(22L, 2L, "published");
        ArticleSaveDTO saveDTO = articleSaveDTO();
        saveDTO.setTagIds(List.of(4L, 5L));
        when(articleMapper.selectById(22L)).thenReturn(article);
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of(articleTag(22L, 4L), articleTag(22L, 5L)));
        when(tagMapper.selectBatchIds(any())).thenReturn(List.of(tag(4L, "MyBatis Plus"), tag(5L, "Security")));
        ArgumentCaptor<ArticleTag> articleTagCaptor = ArgumentCaptor.forClass(ArticleTag.class);

        ArticleDetailVO detail = articleService.updateDraftArticle(22L, saveDTO);

        verify(articleTagMapper).delete(any(Wrapper.class));
        verify(articleTagMapper, times(2)).insert(articleTagCaptor.capture());
        assertThat(articleTagCaptor.getAllValues())
                .extracting(ArticleTag::getArticleId, ArticleTag::getTagId)
                .containsExactly(tuple(22L, 4L), tuple(22L, 5L));
        assertThat(detail.getTags()).extracting("name").containsExactly("MyBatis Plus", "Security");
    }

    @Test
    void updateDraftArticleClearsTagRelationsWhenTagIdsEmpty() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        Article article = article(23L, 2L, "published");
        ArticleSaveDTO saveDTO = articleSaveDTO();
        saveDTO.setTagIds(List.of());
        when(articleMapper.selectById(23L)).thenReturn(article);
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        ArticleDetailVO detail = articleService.updateDraftArticle(23L, saveDTO);

        verify(articleTagMapper).delete(any(Wrapper.class));
        verify(articleTagMapper, never()).insert(any(ArticleTag.class));
        assertThat(detail.getTags()).isEmpty();
    }

    @Test
    void updateDraftArticleThrowsNotFoundWhenMissing() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        when(articleMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> articleService.updateDraftArticle(99L, articleSaveDTO()))
                .isInstanceOfSatisfying(BusinessException.class, exception -> {
                    assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND);
                    assertThat(exception.getMessage()).isEqualTo("article not found");
                });
    }

    @Test
    void publishArticleReturnsPublishedDetail() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        Article article = article(24L, 2L, "draft");
        article.setTitle("Ready");
        article.setContentMd("# Ready");
        when(articleMapper.selectById(24L)).thenReturn(article);
        when(categoryMapper.selectById(2L)).thenReturn(category(2L, "Backend"));
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of(articleTag(24L, 3L)));
        when(tagMapper.selectBatchIds(any())).thenReturn(List.of(tag(3L, "Spring Boot")));
        ArgumentCaptor<Article> articleCaptor = ArgumentCaptor.forClass(Article.class);

        ArticleDetailVO detail = articleService.publishArticle(24L);

        verify(articleMapper).updateById(articleCaptor.capture());
        assertThat(articleCaptor.getValue().getStatus()).isEqualTo("published");
        assertThat(articleCaptor.getValue().getPublishedAt()).isNotNull();
        assertThat(articleCaptor.getValue().getUpdatedAt()).isNotNull();
        verify(articleTagMapper, never()).delete(any(Wrapper.class));
        assertThat(detail.getStatus()).isEqualTo("published");
        assertThat(detail.getPublishedAt()).isNotNull();
    }

    @Test
    void publishArticleRejectsEmptyTitle() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        Article article = article(25L, 2L, "draft");
        article.setTitle(" ");
        article.setContentMd("# Ready");
        when(articleMapper.selectById(25L)).thenReturn(article);

        assertThatThrownBy(() -> articleService.publishArticle(25L))
                .isInstanceOfSatisfying(BusinessException.class, exception -> {
                    assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.BAD_REQUEST);
                    assertThat(exception.getMessage()).isEqualTo("title is required");
                });
    }

    @Test
    void publishArticleRejectsEmptyContent() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        Article article = article(26L, 2L, "draft");
        article.setTitle("Ready");
        article.setContentMd(" ");
        when(articleMapper.selectById(26L)).thenReturn(article);

        assertThatThrownBy(() -> articleService.publishArticle(26L))
                .isInstanceOfSatisfying(BusinessException.class, exception -> {
                    assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.BAD_REQUEST);
                    assertThat(exception.getMessage()).isEqualTo("content is required");
                });
    }

    @Test
    void publishArticleThrowsNotFoundWhenMissing() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        when(articleMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> articleService.publishArticle(99L))
                .isInstanceOfSatisfying(BusinessException.class, exception -> {
                    assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND);
                    assertThat(exception.getMessage()).isEqualTo("article not found");
                });
    }

    @Test
    void previewAdminArticleReturnsDetailWithoutChangingStatus() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        Article article = article(27L, 2L, "draft");
        article.setContentMd("# Preview");
        when(articleMapper.selectById(27L)).thenReturn(article);
        when(articleTagMapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        ArticleDetailVO detail = articleService.previewAdminArticle(27L);

        verify(articleMapper, never()).updateById(any(Article.class));
        assertThat(detail.getStatus()).isEqualTo("draft");
        assertThat(detail.getContentMd()).isEqualTo("# Preview");
    }

    @Test
    void deleteAdminArticleRemovesArticleAndTagRelations() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        when(articleMapper.selectById(28L)).thenReturn(article(28L, 2L, "draft"));

        articleService.deleteAdminArticle(28L);

        verify(articleTagMapper).delete(any(Wrapper.class));
        verify(articleMapper).deleteById(28L);
    }

    @Test
    void deleteAdminArticleThrowsNotFoundWhenMissing() {
        ArticleServiceImpl articleService = new ArticleServiceImpl(
                articleMapper, categoryMapper, tagMapper, articleTagMapper);
        when(articleMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> articleService.deleteAdminArticle(99L))
                .isInstanceOfSatisfying(BusinessException.class, exception -> {
                    assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND);
                    assertThat(exception.getMessage()).isEqualTo("article not found");
                });
    }

    private Article article(Long id, Long categoryId, String status) {
        Article article = new Article();
        article.setId(id);
        article.setCategoryId(categoryId);
        article.setTitle("Spring Boot Guide");
        article.setSummary("summary");
        article.setCoverImage("/cover.png");
        article.setStatus(status);
        article.setIsTop(false);
        article.setViewCount(12L);
        article.setLikeCount(3L);
        article.setCommentCount(4L);
        article.setAuthorId(7L);
        article.setContentMd("# Draft");
        article.setCreatedAt(LocalDateTime.of(2026, 5, 19, 10, 0));
        article.setPublishedAt(LocalDateTime.of(2026, 5, 20, 10, 0));
        article.setUpdatedAt(LocalDateTime.of(2026, 5, 21, 10, 0));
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

    private ArticleSaveDTO articleSaveDTO() {
        ArticleSaveDTO saveDTO = new ArticleSaveDTO();
        saveDTO.setTitle("Spring Boot Guide");
        saveDTO.setSummary("summary");
        saveDTO.setContentMd("# Draft");
        saveDTO.setCoverImage("/cover.png");
        saveDTO.setCategoryId(2L);
        saveDTO.setTagIds(List.of(3L));
        return saveDTO;
    }
}
