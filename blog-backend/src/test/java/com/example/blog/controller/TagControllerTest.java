package com.example.blog.controller;

import com.example.blog.common.Result;
import com.example.blog.service.TagService;
import com.example.blog.vo.TagVO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TagControllerTest {

    @Test
    void listPublicTagsReturnsSuccessResult() {
        TagService tagService = mock(TagService.class);
        TagVO tagVO = new TagVO();
        tagVO.setId(1L);
        tagVO.setName("Spring");
        when(tagService.listPublicTags()).thenReturn(List.of(tagVO));
        TagController controller = new TagController(tagService);

        Result<List<TagVO>> result = controller.listPublicTags();

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).containsExactly(tagVO);
    }
}
