package com.lab3.exception;

/** 业务异常：校验不通过时抛出，消息可以直接展示给用户 */
public class BizException extends RuntimeException {
    public BizException(String message) { super(message); }
}
