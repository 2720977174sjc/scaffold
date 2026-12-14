package com.aurora.scaffold.common.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

import static com.aurora.scaffold.common.constant.ResultCode.BUSINESS_ERROR;

/**
 * 自定义业务异常类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BusinessException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  private int code;
  private String message;

  public BusinessException(String message) {
    super(message);
    this.code = BUSINESS_ERROR;
    this.message = message;
  }

  public BusinessException(int code, String message) {
    super(message);
    this.code = code;
    this.message = message;
  }

  public BusinessException(int code, String message, Throwable cause) {
    super(message, cause);
    this.code = code;
    this.message = message;
  }
}
