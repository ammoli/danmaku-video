package com.danmaku.common.exception;

import com.danmaku.common.util.RespResult;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 统一处理系统中抛出的各种异常
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常
     *
     * @param e 业务异常
     * @return 错误响应结果
     */
    @ExceptionHandler(BusinessException.class)
    public RespResult<Void> handleBusinessException(BusinessException e) {
        return RespResult.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理方法参数校验异常
     *
     * @param e 参数校验异常
     * @return 错误响应结果
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public RespResult<Void> handleValidException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldError() != null
                ? e.getBindingResult().getFieldError().getDefaultMessage()
                : "参数校验失败";
        return RespResult.error(400, message);
    }

    /**
     * 处理参数绑定异常
     *
     * @param e 参数绑定异常
     * @return 错误响应结果
     */
    @ExceptionHandler(BindException.class)
    public RespResult<Void> handleBindException(BindException e) {
        String message = e.getFieldError() != null
                ? e.getFieldError().getDefaultMessage()
                : "参数绑定失败";
        return RespResult.error(400, message);
    }

    /**
     * 处理通用异常
     *
     * @param e 异常
     * @return 错误响应结果
     */
    @ExceptionHandler(Exception.class)
    public RespResult<Void> handleException(Exception e) {
        e.printStackTrace();
        return RespResult.error("服务器内部错误: " + e.getMessage());
    }
}
