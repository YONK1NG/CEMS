package com.cems.common.result;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record Result<T>(int code, String message, T data) {
    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "success", data);
    }
    public static <T> Result<T> fail(ErrorCode error, T data) {
        return new Result<>(error.code(), error.message(), data);
    }
    public static <T> Result<T> fail(ErrorCode error) {
        return fail(error, null);
    }
}
