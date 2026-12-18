package com.echo.course.ui;

import java.io.Serial;
//它表示整个会话到此结束，不是某个方法需要处理的局部错误，没必要让每一层都写throws
public class EndOfInputException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;
    public EndOfInputException() {
        super("输入已结束");
    }
}