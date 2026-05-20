package com.example.blog.dto;

import lombok.Data;

@Data
public class CategoryDTO {
    private Long id;
    private String name;
    private String description;
    private Integer sortOrder;
    private Integer status;
}
