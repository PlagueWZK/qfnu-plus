package io.github.plaguewzk.qfnuplusbackend.interceptor;

import io.github.plaguewzk.qfnuplusbackend.config.TokenStore;
import io.github.plaguewzk.qfnuplusbackend.context.ClientContext;
import io.github.plaguewzk.qfnujavaapi.QFNUClient;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 从 Authorization 头中提取 Bearer token，查找对应的 QFNUClient，
 * 注入到 ClientContext 供后续业务代码使用。
 *
 * @author PlagueWZK
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {
    private static final String AUTH_STRING = "Authorization";
    private static final String BEARER_STRING = "Bearer ";

    private final TokenStore tokenStore;

    public AuthInterceptor(TokenStore tokenStore) {
        this.tokenStore = tokenStore;
    }

    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull Object handler
    ) {
        String token = extractToken(request);
        if (token == null) {
            response.setStatus(401);
            return false;
        }
        QFNUClient client = tokenStore.get(token);
        if (client == null) {
            response.setStatus(401);
            return false;
        }
        ClientContext.set(client);
        return true;
    }

    @Override
    public void afterCompletion(
            @NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler,
            Exception ex
    ) {
        ClientContext.clear();
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(AUTH_STRING);
        if (header != null && header.startsWith(BEARER_STRING)) {
            return header.substring(BEARER_STRING.length());
        }
        return null;
    }
}
