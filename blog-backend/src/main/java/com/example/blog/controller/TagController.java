package com.example.blog.controller;

import com.example.blog.common.Result;
import com.example.blog.service.TagService;
import com.example.blog.vo.TagVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public Result<List<TagVO>> listPublicTags() {
        return Result.success(tagService.listPublicTags());
    }
}
