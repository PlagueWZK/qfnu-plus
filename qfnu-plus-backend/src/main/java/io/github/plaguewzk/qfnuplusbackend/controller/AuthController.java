package io.github.plaguewzk.qfnuplusbackend.controller;

import io.github.plaguewzk.qfnuplusbackend.model.Result;
import io.github.plaguewzk.qfnuplusbackend.model.dto.LoginDTO;
import io.github.plaguewzk.qfnuplusbackend.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

/**
 * @author PlagueWZK
 */
@RestController
@RequestMapping("/api/v1")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 登录 — 用学号密码换取 token。
     * 凭证错误由 GlobalExceptionHandler 统一处理。
     */
    @PostMapping("/login")
    public Result login(@RequestBody LoginDTO dto) {
        String token = authService.login(dto.studentID(), dto.password());
        return Result.success(token);
    }

    /**
     * 登出 — 销毁服务端持有的 QFNUClient。
     * token 缺失已在 AuthInterceptor 中拦截（401），此处必有 token。
     */
    @PostMapping("/logout")
    public Result logout(HttpServletRequest request) {
        authService.logout(extractToken(request));
        return Result.success();
    }

    private String extractToken(HttpServletRequest request) {
        return request.getHeader("Authorization").substring(7);
    }
}
