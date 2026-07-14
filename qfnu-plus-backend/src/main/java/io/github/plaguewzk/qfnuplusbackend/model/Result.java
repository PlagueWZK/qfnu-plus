package io.github.plaguewzk.qfnuplusbackend.model;

public record Result(int code, String message, Object data) {
    public static Result success() {
        return new Result(200, "success", null);
    }

    public static Result success(Object data) {
        return new Result(200, "success", data);
    }

    public static Result failure(String message) {
        return new Result(500, message, null);
    }
}
