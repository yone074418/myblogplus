package com.example.blog.service;

import com.example.blog.common.PageResult;
import com.example.blog.vo.ArticleDetailVO;
import com.example.blog.vo.ArticleVO;

public interface ArticleService {

    PageResult<ArticleVO> pagePublicArticles(long pageNum, long pageSize, String keyword, Long categoryId, Long tagId);

    ArticleDetailVO getPublicArticleDetail(Long id);
}
