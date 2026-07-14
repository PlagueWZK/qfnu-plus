package io.github.plaguewzk.qfnuplusbackend.context;

import io.github.plaguewzk.qfnujavaapi.QFNUClient;

/**
 * 请求级别的 QFNUClient 持有者，通过 ThreadLocal 保证线程隔离。
 * AuthInterceptor 在 preHandle 中设置，在 afterCompletion 中清除。
 *
 * @author PlagueWZK
 */
public class ClientContext {

    private static final ThreadLocal<QFNUClient> HOLDER = new ThreadLocal<>();

    public static void set(QFNUClient client) {
        HOLDER.set(client);
    }

    public static QFNUClient get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
