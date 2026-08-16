package com.github.ryuunami.momo.common.exception;

import java.io.Serial;

/**
 * 用于处理业务性错误
 * @see "如创建用户时发现机构不存在等"
 * @author ryuunami
 */
public class CommonUnprocessableEntityException extends RuntimeException {

  @Serial
  private static final long serialVersionUID = 1L;


  public CommonUnprocessableEntityException(String msg) {
    super(msg);
  }
  @Override
  public synchronized Throwable fillInStackTrace() {
    return this;
  }

}
