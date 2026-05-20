package com.example.blog.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class RedisConfigTest {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
    void stringRedisTemplateBeanIsAvailable() {
        assertThat(stringRedisTemplate).isNotNull();
    }
}
