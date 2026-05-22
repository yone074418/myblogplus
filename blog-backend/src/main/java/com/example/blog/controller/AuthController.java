package com.example.blog.controller;

import com.example.blog.common.Result;
import com.example.blog.dto.LoginDTO;
import com.example.blog.security.LoginUser;
import com.example.blog.service.AuthService;
import com.example.blog.vo.LoginVO;
import com.example.blog.vo.UserInfoVO;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        return Result.success(authService.login(loginDTO));
    }

    @GetMapping("/me")
    public Result<UserInfoVO> me(@AuthenticationPrincipal LoginUser loginUser) {
        UserInfoVO userInfoVO = new UserInfoVO();
        userInfoVO.setId(loginUser.getId());
        userInfoVO.setUsername(loginUser.getUsername());
        userInfoVO.setRole(loginUser.getRole());
        return Result.success(userInfoVO);
    }

    @GetMapping("/check")
    public Result<String> checkLogin() {
        return Result.success("ok");
    }
}
