package com.bage.study.service.ops.web;

/**
 * 统一响应结构：success=是否成功，message=提示信息，data=业务数据。
 */
public final class ApiResult<T> {

    public final boolean success;
    public final String message;
    public final T data;

    private ApiResult(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiResult<T> ok(T data) {
        return new ApiResult<>(true, "ok", data);
    }

    public static <T> ApiResult<T> fail(String message) {
        return new ApiResult<>(false, message, null);
    }
}
