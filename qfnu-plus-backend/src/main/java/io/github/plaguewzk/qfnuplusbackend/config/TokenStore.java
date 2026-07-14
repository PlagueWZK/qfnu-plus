package io.github.plaguewzk.qfnuplusbackend.config;

import io.github.plaguewzk.qfnujavaapi.QFNUClient;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 内存中维护 token → QFNUClient 的映射。
 * 用户登录后创建，登出或 session 关闭时移除。
 *
 * @author PlagueWZK
 */
@Component
public class TokenStore {

    private final Map<String, QFNUClient> store = new ConcurrentHashMap<>();

    public void put(String token, QFNUClient client) {
        store.put(token, client);
    }

    public QFNUClient get(String token) {
        return store.get(token);
    }

    public void remove(String token) {
        store.remove(token);
    }
}
