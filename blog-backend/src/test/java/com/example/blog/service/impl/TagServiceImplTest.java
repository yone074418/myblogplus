package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.example.blog.entity.Tag;
import com.example.blog.mapper.TagMapper;
import com.example.blog.vo.TagVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TagServiceImplTest {

    @Mock
    private TagMapper tagMapper;

    @Test
    void listPublicTagsReturnsTagsAsVOs() {
        TagServiceImpl tagService = new TagServiceImpl(tagMapper);
        when(tagMapper.selectList(any(Wrapper.class))).thenReturn(List.of(
                tag(3L, "Spring", "#409eff", 9L),
                tag(1L, "Vue", "#42b883", 4L)
        ));

        List<TagVO> result = tagService.listPublicTags();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(TagVO::getId).containsExactly(3L, 1L);
        assertThat(result).extracting(TagVO::getName).containsExactly("Spring", "Vue");
        assertThat(result).extracting(TagVO::getColor).containsExactly("#409eff", "#42b883");
        assertThat(result).extracting(TagVO::getArticleCount).containsExactly(9L, 4L);
    }

    @Test
    void listPublicTagsQueriesRowsWithRequiredOrder() {
        TagServiceImpl tagService = new TagServiceImpl(tagMapper);
        when(tagMapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        tagService.listPublicTags();

        ArgumentCaptor<Wrapper<Tag>> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(tagMapper).selectList(wrapperCaptor.capture());
        String sqlSegment = wrapperCaptor.getValue().getSqlSegment();
        assertThat(sqlSegment).contains("article_count DESC");
        assertThat(sqlSegment).contains("id DESC");
    }

    private Tag tag(Long id, String name, String color, Long articleCount) {
        Tag tag = new Tag();
        tag.setId(id);
        tag.setName(name);
        tag.setColor(color);
        tag.setArticleCount(articleCount);
        return tag;
    }
}
