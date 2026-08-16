package com.github.ryuunami.momo.common.exception;

import java.io.Serial;

/**
 * 资源不存在
 * @author ryuunami
 */
public class CommonResourceNotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private String message;
    public CommonResourceNotFoundException() {
        super();
        this.message = "未找到资源";
    }
    public CommonResourceNotFoundException(String message) {
        super(message);
        this.message = message;
    }
    @Override
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}
