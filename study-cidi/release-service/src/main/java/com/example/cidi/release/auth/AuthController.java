package com.example.cidi.release.auth;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        return authService.authenticate(request.username(), request.password())
                .map(user -> {
                    session.setAttribute("userId", user.getId());
                    session.setAttribute("username", user.getUsername());
                    return Map.<String, Object>of(
                            "username", user.getUsername(),
                            "displayName", user.getDisplayName());
                })
                .orElseThrow(() -> new IllegalArgumentException("用户名或密码不正确"));
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpSession session) {
        session.invalidate();
        return Map.of("message", "已退出");
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpSession session) {
        Object username = session.getAttribute("username");
        if (username == null) {
            throw new IllegalArgumentException("未登录");
        }
        return Map.of("username", username);
    }
}
