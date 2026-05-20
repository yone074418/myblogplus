package com.example.blog.dto;

import lombok.Data;

@Data
public class CommentDTO {
    private Long articleId;
    private Long parentId;
    private String nickname;
    private String email;
    private String content;
}
