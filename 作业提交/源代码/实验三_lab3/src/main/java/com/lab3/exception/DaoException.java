package com.lab3.exception;

/** 数据访问异常：DAO 层把 SQLException 统一包装成运行时异常向上抛 */
public class DaoException extends RuntimeException {
    public DaoException(String message, Throwable cause) { super(message, cause); }
}
