package com.example.fusionsystem.exception;

import com.example.fusionsystem.common.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class GlobalExceptionHander { // 注意你的类名拼写 Hander 还是 Handler

    /**
     * 捕获自定义的业务异常 ServiceException
     */
    @ExceptionHandler(ServiceException.class)
    public Result handle(ServiceException se){
        return Result.error(se.getCode(), se.getMessage());
    }

    /**
     * 补充1：捕获请求参数解析异常（如 JSON 格式错误、类型不匹配等导致的 400）
     * 就是你刚才遇到的情况
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        return Result.error("400", "请求参数格式错误，请检查 JSON 语法");
    }

    /**
     * 补充2：捕获其他所有未处理的异常，做一个兜底
     */
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        e.printStackTrace(); // 在控制台打印真实报错信息，方便后端排查
        return Result.error("500", "系统内部错误，请联系管理员");
    }
}
