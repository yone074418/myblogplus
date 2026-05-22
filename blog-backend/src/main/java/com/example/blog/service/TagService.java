package com.example.blog.service;

import com.example.blog.vo.TagVO;

import java.util.List;

public interface TagService {
    List<TagVO> listPublicTags();
}
