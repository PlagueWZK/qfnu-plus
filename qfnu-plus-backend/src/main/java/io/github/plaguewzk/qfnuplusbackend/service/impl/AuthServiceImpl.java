package io.github.plaguewzk.qfnuplusbackend.service.impl;

import io.github.plaguewzk.qfnuplusbackend.config.TokenStore;
import io.github.plaguewzk.qfnuplusbackend.service.AuthService;
import io.github.plaguewzk.qfnujavaapi.QFNUClient;
import io.github.plaguewzk.qfnujavaapi.service.LoginService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * @author PlagueWZK
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final TokenStore tokenStore;

    public AuthServiceImpl(TokenStore tokenStore) {
        this.tokenStore = tokenStore;
    }

    @Override
    public String login(String studentID, String password) {
        QFNUClient client = QFNUClient.builder()
                .account(studentID, password)
                .build();

        // 立即调用 autoLogin 验证凭证，密码错误会抛 InvalidCredentialsException
        LoginService loginService = client.service(LoginService.class);
        loginService.autoLogin(10);

        String token = UUID.randomUUID().toString();
        tokenStore.put(token, client);
        log.info("用户 {} 登录成功", studentID);
        return token;
    }

    @Override
    public void logout(String token) {
        QFNUClient client = tokenStore.get(token);
        if (client != null) {
            client.service(LoginService.class).logout();
            tokenStore.remove(token);
            log.info("token {} 已登出", token.substring(0, 8));
        }
    }
}
