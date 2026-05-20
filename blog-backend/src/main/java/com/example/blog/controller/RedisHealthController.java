package com.example.blog.controller;

import com.example.blog.common.Result;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class RedisHealthController {

    private final RedisConnectionFactory redisConnectionFactory;

    public RedisHealthController(RedisConnectionFactory redisConnectionFactory) {
        this.redisConnectionFactory = redisConnectionFactory;
    }

    @GetMapping("/redis")
    public Result<Map<String, String>> redis() {
        try (RedisConnection connection = redisConnectionFactory.getConnection()) {
            String pong = connection.ping();
            return Result.success(Map.of("status", "UP", "ping", pong));
        }
    }
}
