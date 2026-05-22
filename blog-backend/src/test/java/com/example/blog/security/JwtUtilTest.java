package com.example.blog.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "01234567890123456789012345678901");
        ReflectionTestUtils.setField(jwtUtil, "expireSeconds", 7200L);
    }

    @Test
    void createTokenCanBeParsedBackToLoginUser() {
        String token = jwtUtil.createToken(new LoginUser(1L, "admin", "admin"));

        LoginUser loginUser = jwtUtil.parseToken(token);

        assertThat(loginUser.getId()).isEqualTo(1L);
        assertThat(loginUser.getUsername()).isEqualTo("admin");
        assertThat(loginUser.getRole()).isEqualTo("admin");
    }

    @Test
    void parseTokenRejectsInvalidToken() {
        assertThatThrownBy(() -> jwtUtil.parseToken("bad-token"))
                .isInstanceOf(RuntimeException.class);
    }
}
