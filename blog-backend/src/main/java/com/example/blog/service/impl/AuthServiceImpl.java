package com.example.blog.service.impl;

import com.example.blog.common.ErrorCode;
import com.example.blog.dto.LoginDTO;
import com.example.blog.exception.BusinessException;
import com.example.blog.service.AuthService;
import com.example.blog.vo.LoginVO;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        throw new BusinessException(ErrorCode.BAD_REQUEST, "login will be implemented in V0.2");
    }
}
