package com.example.blog.security;

import com.example.blog.BlogApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(classes = BlogApplication.class)
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "jwt.secret=01234567890123456789012345678901",
        "jwt.expire-seconds=7200"
})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtUtil, "secret", "01234567890123456789012345678901");
        ReflectionTestUtils.setField(jwtUtil, "expireSeconds", 7200L);
    }

    @Test
    void adminApiRejectsRequestWithoutToken() throws Exception {
        mockMvc.perform(get("/api/admin/auth/check"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void adminApiRejectsNonAdminToken() throws Exception {
        String token = jwtUtil.createToken(new LoginUser(2L, "writer", "user"));

        mockMvc.perform(get("/api/admin/auth/check")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    void adminApiAllowsAdminToken() throws Exception {
        String token = jwtUtil.createToken(new LoginUser(1L, "admin", "admin"));

        mockMvc.perform(get("/api/admin/auth/check")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("ok"));
    }

    @Test
    void currentUserApiReturnsTokenUserInfo() throws Exception {
        String token = jwtUtil.createToken(new LoginUser(1L, "admin", "admin"));

        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.role").value("admin"));
    }

    @Test
    void authCheckApiAllowsValidToken() throws Exception {
        String token = jwtUtil.createToken(new LoginUser(1L, "admin", "admin"));

        mockMvc.perform(get("/api/auth/check")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("ok"));
    }

    @Test
    @WithMockUser
    void publicApiDoesNotRequireAdminRole() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
    }
}
