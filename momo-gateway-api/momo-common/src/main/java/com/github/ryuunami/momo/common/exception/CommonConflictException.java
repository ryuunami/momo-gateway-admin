package com.github.ryuunami.momo.common.exception;

import java.io.Serial;

/**
 * 用于处理资源冲突异常
 * @author ryuunami
 */
public class CommonConflictException extends RuntimeException {

  @Serial
  private static final long serialVersionUID = 1L;


  public CommonConflictException(String msg) {
    super(msg);
  }
  @Override
  public synchronized Throwable fillInStackTrace() {
    return this;
  }

}
