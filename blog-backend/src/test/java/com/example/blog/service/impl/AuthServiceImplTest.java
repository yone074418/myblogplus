package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.example.blog.common.ErrorCode;
import com.example.blog.dto.LoginDTO;
import com.example.blog.entity.User;
import com.example.blog.exception.BusinessException;
import com.example.blog.mapper.UserMapper;
import com.example.blog.security.JwtUtil;
import com.example.blog.vo.LoginVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtUtil jwtUtil;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void loginReturnsTokenAndUserInfoWhenCredentialsAreValid() {
        User user = enabledAdmin("admin", passwordEncoder.encode("secret"));
        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(user);
        when(jwtUtil.createToken(any())).thenReturn("jwt-token");
        AuthServiceImpl authService = new AuthServiceImpl(userMapper, passwordEncoder, jwtUtil);

        LoginVO loginVO = authService.login(loginDTO("admin", "secret"));

        assertThat(loginVO.getToken()).isEqualTo("jwt-token");
        assertThat(loginVO.getUsername()).isEqualTo("admin");
        assertThat(loginVO.getNickname()).isEqualTo("Administrator");
        assertThat(loginVO.getRole()).isEqualTo("admin");
    }

    @Test
    void loginRejectsUnknownUsername() {
        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(null);
        AuthServiceImpl authService = new AuthServiceImpl(userMapper, passwordEncoder, jwtUtil);

        assertThatThrownBy(() -> authService.login(loginDTO("missing", "secret")))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.UNAUTHORIZED));
    }

    @Test
    void loginRejectsInvalidPassword() {
        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(enabledAdmin("admin", passwordEncoder.encode("secret")));
        AuthServiceImpl authService = new AuthServiceImpl(userMapper, passwordEncoder, jwtUtil);

        assertThatThrownBy(() -> authService.login(loginDTO("admin", "wrong")))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.UNAUTHORIZED));
    }

    @Test
    void loginRejectsDisabledUser() {
        User user = enabledAdmin("admin", passwordEncoder.encode("secret"));
        user.setStatus(0);
        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(user);
        AuthServiceImpl authService = new AuthServiceImpl(userMapper, passwordEncoder, jwtUtil);

        assertThatThrownBy(() -> authService.login(loginDTO("admin", "secret")))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.FORBIDDEN));
    }

    private LoginDTO loginDTO(String username, String password) {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername(username);
        loginDTO.setPassword(password);
        return loginDTO;
    }

    private User enabledAdmin(String username, String password) {
        User user = new User();
        user.setId(1L);
        user.setUsername(username);
        user.setPassword(password);
        user.setNickname("Administrator");
        user.setRole("admin");
        user.setStatus(1);
        return user;
    }
}
