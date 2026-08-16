package com.github.ryuunami.momo.common.exception;

import java.io.Serial;

/**
 * 用于处理请求异常
 * @author ryuunami
 */
public class CommonBadRequestException extends RuntimeException {

  @Serial
  private static final long serialVersionUID = 1L;


  public CommonBadRequestException(String msg) {
    super(msg);
  }

  @Override
  public synchronized Throwable fillInStackTrace() {
    return this;
  }
}
