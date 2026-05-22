package com.example.blog.controller;

import com.example.blog.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    @GetMapping("/check")
    public Result<String> checkAdminPermission() {
        return Result.success("ok");
    }
}
