package com.example.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticleVO {
    private Long id;
    private String title;
    private String summary;
    private String coverImage;
    private String status;
    private Long categoryId;
    private String categoryName;
    private List<TagVO> tags;
    private Long viewCount;
    private LocalDateTime publishedAt;
}
