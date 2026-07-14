package io.github.plaguewzk.qfnuplusbackend.handler;

import io.github.plaguewzk.qfnuplusbackend.model.Result;
import io.github.plaguewzk.qfnujavaapi.exception.InvalidCredentialsException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理 — 所有 Controller 抛出的异常在此统一兜底，
 * 无需在每个方法里重复 try-catch。
 *
 * @author PlagueWZK
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(InvalidCredentialsException.class)
    public Result handleInvalidCredentials(InvalidCredentialsException e) {
        log.warn("凭证错误: {}", e.getMessage());
        return Result.failure("学号或密码错误");
    }

    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        log.error("未处理异常", e);
        return Result.failure("服务内部异常: " + e.getMessage());
    }
}
