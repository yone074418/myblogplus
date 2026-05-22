package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import com.example.blog.service.ArticleService;
import com.example.blog.vo.ArticleDetailVO;
import com.example.blog.vo.ArticleVO;
import com.example.blog.vo.TagVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl implements ArticleService {

    private static final String STATUS_PUBLISHED = "published";
    private static final String STATUS_DRAFT = "draft";
    private static final long MAX_PAGE_SIZE = 50;

    private final ArticleMapper articleMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final ArticleTagMapper articleTagMapper;

    public ArticleServiceImpl(
            ArticleMapper articleMapper,
            CategoryMapper categoryMapper,
            TagMapper tagMapper,
            ArticleTagMapper articleTagMapper) {
        this.articleMapper = articleMapper;
        this.categoryMapper = categoryMapper;
        this.tagMapper = tagMapper;
        this.articleTagMapper = articleTagMapper;
    }

    @Override
    public PageResult<ArticleVO> pagePublicArticles(long pageNum, long pageSize, String keyword, Long categoryId, Long tagId) {
        long current = Math.max(pageNum, 1);
        long size = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
        List<Long> tagArticleIds = findArticleIdsByTag(tagId);
        if (tagId != null && tagArticleIds.isEmpty()) {
            return new PageResult<>(Collections.emptyList(), 0, current, size);
        }

        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, STATUS_PUBLISHED)
                .eq(categoryId != null, Article::getCategoryId, categoryId)
                .in(tagId != null, Article::getId, tagArticleIds)
                .and(StringUtils.hasText(keyword), wrapper -> wrapper
                        .like(Article::getTitle, keyword)
                        .or()
                        .like(Article::getSummary, keyword))
                .orderByDesc(Article::getIsTop)
                .orderByDesc(Article::getPublishedAt)
                .orderByDesc(Article::getCreatedAt);

        Page<Article> articlePage = articleMapper.selectPage(new Page<>(current, size), queryWrapper);
        List<ArticleVO> articleVOList = toArticleVOList(articlePage.getRecords());
        return new PageResult<>(articleVOList, articlePage.getTotal(), articlePage.getCurrent(), articlePage.getSize());
    }

    @Override
    public ArticleDetailVO getPublicArticleDetail(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null || !STATUS_PUBLISHED.equals(article.getStatus())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "article not found");
        }

        return toArticleDetailVO(article);
    }

    @Override
    public PageResult<ArticleVO> pageAdminArticles(long pageNum, long pageSize, String keyword, String status, Long categoryId) {
        long current = Math.max(pageNum, 1);
        long size = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);

        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<Article>()
                .eq(StringUtils.hasText(status), Article::getStatus, status)
                .eq(categoryId != null, Article::getCategoryId, categoryId)
                .and(StringUtils.hasText(keyword), wrapper -> wrapper
                        .like(Article::getTitle, keyword)
                        .or()
                        .like(Article::getSummary, keyword))
                .orderByDesc(Article::getIsTop)
                .orderByDesc(Article::getUpdatedAt)
                .orderByDesc(Article::getId);

        Page<Article> articlePage = articleMapper.selectPage(new Page<>(current, size), queryWrapper);
        List<ArticleVO> articleVOList = toArticleVOList(articlePage.getRecords());
        return new PageResult<>(articleVOList, articlePage.getTotal(), articlePage.getCurrent(), articlePage.getSize());
    }

    @Override
    public ArticleDetailVO getAdminArticleDetail(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "article not found");
        }

        return toArticleDetailVO(article);
    }

    @Override
    public ArticleDetailVO createDraftArticle(ArticleSaveDTO saveDTO, LoginUser loginUser) {
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "unauthorized");
        }

        LocalDateTime now = LocalDateTime.now();
        Article article = new Article();
        article.setAuthorId(loginUser.getId());
        article.setCategoryId(saveDTO.getCategoryId());
        article.setTitle(saveDTO.getTitle());
        article.setSummary(saveDTO.getSummary());
        article.setContentMd(saveDTO.getContentMd());
        article.setCoverImage(saveDTO.getCoverImage());
        article.setStatus(STATUS_DRAFT);
        article.setIsTop(Boolean.TRUE.equals(saveDTO.getIsTop()));
        article.setViewCount(0L);
        article.setLikeCount(0L);
        article.setCommentCount(0L);
        article.setPublishedAt(null);
        article.setCreatedAt(now);
        article.setUpdatedAt(now);
        articleMapper.insert(article);

        if (saveDTO.getTagIds() != null && !saveDTO.getTagIds().isEmpty()) {
            for (Long tagId : saveDTO.getTagIds()) {
                ArticleTag articleTag = new ArticleTag();
                articleTag.setArticleId(article.getId());
                articleTag.setTagId(tagId);
                articleTag.setCreatedAt(now);
                articleTagMapper.insert(articleTag);
            }
        }

        return toArticleDetailVO(article);
    }

    @Override
    public ArticleDetailVO updateDraftArticle(Long id, ArticleSaveDTO saveDTO) {
        Article article = findAdminArticleOrThrow(id);
        LocalDateTime now = LocalDateTime.now();

        article.setCategoryId(saveDTO.getCategoryId());
        article.setTitle(saveDTO.getTitle());
        article.setSummary(saveDTO.getSummary());
        article.setContentMd(saveDTO.getContentMd());
        article.setCoverImage(saveDTO.getCoverImage());
        article.setStatus(STATUS_DRAFT);
        article.setIsTop(Boolean.TRUE.equals(saveDTO.getIsTop()));
        article.setPublishedAt(null);
        article.setUpdatedAt(now);
        articleMapper.updateById(article);

        replaceArticleTags(article.getId(), saveDTO.getTagIds(), now);
        return toArticleDetailVO(article);
    }

    @Override
    public ArticleDetailVO publishArticle(Long id) {
        Article article = findAdminArticleOrThrow(id);
        if (!StringUtils.hasText(article.getTitle())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "title is required");
        }
        if (!StringUtils.hasText(article.getContentMd())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "content is required");
        }

        LocalDateTime now = LocalDateTime.now();
        article.setStatus(STATUS_PUBLISHED);
        article.setPublishedAt(now);
        article.setUpdatedAt(now);
        articleMapper.updateById(article);
        return toArticleDetailVO(article);
    }

    @Override
    public ArticleDetailVO previewAdminArticle(Long id) {
        return toArticleDetailVO(findAdminArticleOrThrow(id));
    }

    @Override
    public void deleteAdminArticle(Long id) {
        findAdminArticleOrThrow(id);
        deleteArticleTags(id);
        articleMapper.deleteById(id);
    }

    private Article findAdminArticleOrThrow(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "article not found");
        }
        return article;
    }

    private void replaceArticleTags(Long articleId, List<Long> tagIds, LocalDateTime now) {
        deleteArticleTags(articleId);
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        for (Long tagId : tagIds) {
            ArticleTag articleTag = new ArticleTag();
            articleTag.setArticleId(articleId);
            articleTag.setTagId(tagId);
            articleTag.setCreatedAt(now);
            articleTagMapper.insert(articleTag);
        }
    }

    private void deleteArticleTags(Long articleId) {
        articleTagMapper.delete(new LambdaQueryWrapper<ArticleTag>()
                .eq(ArticleTag::getArticleId, articleId));
    }

    private ArticleDetailVO toArticleDetailVO(Article article) {
        ArticleDetailVO detailVO = new ArticleDetailVO();
        fillBaseArticleVO(detailVO, article);
        detailVO.setContentMd(article.getContentMd());

        if (article.getCategoryId() != null) {
            Category category = categoryMapper.selectById(article.getCategoryId());
            if (category != null) {
                detailVO.setCategoryName(category.getName());
            }
        }
        detailVO.setTags(findTagsByArticleId(article.getId()));
        return detailVO;
    }

    private List<Long> findArticleIdsByTag(Long tagId) {
        if (tagId == null) {
            return Collections.emptyList();
        }
        return articleTagMapper.selectList(new LambdaQueryWrapper<ArticleTag>()
                        .eq(ArticleTag::getTagId, tagId))
                .stream()
                .map(ArticleTag::getArticleId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private List<ArticleVO> toArticleVOList(List<Article> articles) {
        if (articles == null || articles.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, String> categoryNameMap = findCategoryNameMap(articles);
        Map<Long, List<TagVO>> tagMap = findTagMap(articles.stream().map(Article::getId).toList());

        List<ArticleVO> articleVOList = new ArrayList<>();
        for (Article article : articles) {
            ArticleVO articleVO = new ArticleVO();
            fillBaseArticleVO(articleVO, article);
            articleVO.setCategoryName(categoryNameMap.get(article.getCategoryId()));
            articleVO.setTags(tagMap.getOrDefault(article.getId(), Collections.emptyList()));
            articleVOList.add(articleVO);
        }
        return articleVOList;
    }

    private Map<Long, String> findCategoryNameMap(List<Article> articles) {
        Set<Long> categoryIds = articles.stream()
                .map(Article::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (categoryIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return categoryMapper.selectBatchIds(categoryIds)
                .stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
    }

    private List<TagVO> findTagsByArticleId(Long articleId) {
        Map<Long, List<TagVO>> tagMap = findTagMap(List.of(articleId));
        return tagMap.getOrDefault(articleId, Collections.emptyList());
    }

    private Map<Long, List<TagVO>> findTagMap(List<Long> articleIds) {
        if (articleIds == null || articleIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<ArticleTag> articleTags = articleTagMapper.selectList(new LambdaQueryWrapper<ArticleTag>()
                .in(ArticleTag::getArticleId, articleIds));
        if (articleTags.isEmpty()) {
            return Collections.emptyMap();
        }

        Set<Long> tagIds = articleTags.stream()
                .map(ArticleTag::getTagId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<Long, TagVO> tagVOMap = tagMapper.selectBatchIds(tagIds)
                .stream()
                .map(this::toTagVO)
                .collect(Collectors.toMap(TagVO::getId, Function.identity()));

        return articleTags.stream()
                .filter(articleTag -> tagVOMap.containsKey(articleTag.getTagId()))
                .collect(Collectors.groupingBy(
                        ArticleTag::getArticleId,
                        Collectors.mapping(articleTag -> tagVOMap.get(articleTag.getTagId()), Collectors.toList())));
    }

    private void fillBaseArticleVO(ArticleVO articleVO, Article article) {
        articleVO.setId(article.getId());
        articleVO.setTitle(article.getTitle());
        articleVO.setSummary(article.getSummary());
        articleVO.setCoverImage(article.getCoverImage());
        articleVO.setStatus(article.getStatus());
        articleVO.setCategoryId(article.getCategoryId());
        articleVO.setViewCount(article.getViewCount());
        articleVO.setPublishedAt(article.getPublishedAt());
    }

    private TagVO toTagVO(Tag tag) {
        TagVO tagVO = new TagVO();
        tagVO.setId(tag.getId());
        tagVO.setName(tag.getName());
        tagVO.setColor(tag.getColor());
        tagVO.setArticleCount(tag.getArticleCount());
        return tagVO;
    }
}
