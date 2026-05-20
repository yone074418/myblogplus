package com.example.blog.vo;

import lombok.Data;

@Data
public class CategoryVO {
    private Long id;
    private String name;
    private String description;
    private Long articleCount;
}
