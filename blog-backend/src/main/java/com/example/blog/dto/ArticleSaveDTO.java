package com.example.blog.dto;

import lombok.Data;

import java.util.List;

@Data
public class ArticleSaveDTO {
    private Long id;
    private Long categoryId;
    private String title;
    private String summary;
    private String contentMd;
    private String coverImage;
    private String status;
    private List<Long> tagIds;
    private Boolean isTop;
}
