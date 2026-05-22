package com.example.blog.controller;

import com.example.blog.common.PageResult;
import com.example.blog.common.Result;
import com.example.blog.dto.ArticleSaveDTO;
import com.example.blog.security.LoginUser;
import com.example.blog.service.ArticleService;
import com.example.blog.vo.ArticleDetailVO;
import com.example.blog.vo.ArticleVO;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/articles")
public class AdminArticleController {

    private final ArticleService articleService;

    public AdminArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    public Result<PageResult<ArticleVO>> pageAdminArticles(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long categoryId) {
        return Result.success(articleService.pageAdminArticles(pageNum, pageSize, keyword, status, categoryId));
    }

    @GetMapping("/{id}")
    public Result<ArticleDetailVO> getAdminArticleDetail(@PathVariable Long id) {
        return Result.success(articleService.getAdminArticleDetail(id));
    }

    @PostMapping
    public Result<ArticleDetailVO> createDraftArticle(
            @RequestBody ArticleSaveDTO saveDTO,
            @AuthenticationPrincipal LoginUser loginUser) {
        return Result.success(articleService.createDraftArticle(saveDTO, loginUser));
    }

    @PutMapping("/{id}")
    public Result<ArticleDetailVO> updateDraftArticle(
            @PathVariable Long id,
            @RequestBody ArticleSaveDTO saveDTO) {
        return Result.success(articleService.updateDraftArticle(id, saveDTO));
    }

    @PostMapping("/{id}/publish")
    public Result<ArticleDetailVO> publishArticle(@PathVariable Long id) {
        return Result.success(articleService.publishArticle(id));
    }

    @GetMapping("/{id}/preview")
    public Result<ArticleDetailVO> previewAdminArticle(@PathVariable Long id) {
        return Result.success(articleService.previewAdminArticle(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteArticle(@PathVariable Long id) {
        articleService.deleteAdminArticle(id);
        return Result.success();
    }
}
