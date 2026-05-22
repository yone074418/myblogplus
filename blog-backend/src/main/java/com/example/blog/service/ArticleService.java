package com.example.blog.service;

import com.example.blog.common.PageResult;
import com.example.blog.dto.ArticleSaveDTO;
import com.example.blog.security.LoginUser;
import com.example.blog.vo.ArticleDetailVO;
import com.example.blog.vo.ArticleVO;

public interface ArticleService {

    PageResult<ArticleVO> pagePublicArticles(long pageNum, long pageSize, String keyword, Long categoryId, Long tagId);

    ArticleDetailVO getPublicArticleDetail(Long id);

    PageResult<ArticleVO> pageAdminArticles(long pageNum, long pageSize, String keyword, String status, Long categoryId);

    ArticleDetailVO getAdminArticleDetail(Long id);

    ArticleDetailVO createDraftArticle(ArticleSaveDTO saveDTO, LoginUser loginUser);

    ArticleDetailVO updateDraftArticle(Long id, ArticleSaveDTO saveDTO);

    ArticleDetailVO publishArticle(Long id);

    ArticleDetailVO previewAdminArticle(Long id);

    void deleteAdminArticle(Long id);
}
