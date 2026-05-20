package com.example.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentVO {
    private Long id;
    private Long articleId;
    private String nickname;
    private String content;
    private String status;
    private LocalDateTime createdAt;
}
