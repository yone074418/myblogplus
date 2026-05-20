package com.example.blog.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ResultTest {

    @Test
    void successWrapsDataWithDefaultCodeAndMessage() {
        Result<String> result = Result.success("ok");

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getMessage()).isEqualTo("success");
        assertThat(result.getData()).isEqualTo("ok");
    }

    @Test
    void failWrapsErrorCodeAndMessageWithoutData() {
        Result<Void> result = Result.fail(ErrorCode.BAD_REQUEST, "bad input");

        assertThat(result.getCode()).isEqualTo(400);
        assertThat(result.getMessage()).isEqualTo("bad input");
        assertThat(result.getData()).isNull();
    }
}
