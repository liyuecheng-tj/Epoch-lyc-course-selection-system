package com.echo.course.repository;

//把写文件时的IOException包装成统一的非受检异常，明确告诉上层“用户的修改没有保存成功”

public class DataAccessException extends RuntimeException{
    private static final long serialVersionUID = 1L;
    public DataAccessException(String message) {
        super(message);
    }
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
