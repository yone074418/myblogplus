package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.blog.entity.Tag;
import com.example.blog.mapper.TagMapper;
import com.example.blog.service.TagService;
import com.example.blog.vo.TagVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class 
TagServiceImpl implements TagService {

    private final TagMapper tagMapper;

    public TagServiceImpl(TagMapper tagMapper) {
        this.tagMapper = tagMapper;
    }

    @Override
    public List<TagVO> listPublicTags() {
        return tagMapper.selectList(new QueryWrapper<Tag>()
                        .orderByDesc("article_count")
                        .orderByDesc("id"))
                .stream()
                .map(this::toTagVO)
                .toList();
    }

    private TagVO toTagVO(Tag tag) {
        TagVO tagVO = new TagVO();
        tagVO.setId(tag.getId());
        tagVO.setName(tag.getName());
        tagVO.setColor(tag.getColor());
        tagVO.setArticleCount(tag.getArticleCount());
        return tagVO;
    }
}
