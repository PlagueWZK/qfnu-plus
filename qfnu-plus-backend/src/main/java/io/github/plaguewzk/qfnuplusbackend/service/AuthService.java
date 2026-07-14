package io.github.plaguewzk.qfnuplusbackend.service;

/**
 * @author PlagueWZK
 */
public interface AuthService {

    /**
     * 登录教务系统，返回 token
     */
    String login(String studentID, String password);

    /**
     * 登出，销毁 QFNUClient
     */
    void logout(String token);
}
