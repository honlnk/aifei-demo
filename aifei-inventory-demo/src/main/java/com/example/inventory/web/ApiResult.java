package com.example.inventory.web;

public class ApiResult<T> {

    private boolean success;
    private String message;
    private T data;

    public static <T> ApiResult<T> ok(T data) {
        ApiResult<T> ret = new ApiResult<T>();
        ret.success = true;
        ret.data = data;
        return ret;
    }

    public static <T> ApiResult<T> ok(String message, T data) {
        ApiResult<T> ret = ok(data);
        ret.message = message;
        return ret;
    }

    public static ApiResult<Void> fail(String message) {
        ApiResult<Void> ret = new ApiResult<Void>();
        ret.success = false;
        ret.message = message;
        return ret;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }
}
