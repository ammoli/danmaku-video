package com.danmaku.common.util;

import java.io.Serializable;

/**
 * 统一响应结果类
 * 用于封装API接口的返回数据
 *
 * @param <T> 响应数据类型
 */
public class RespResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 响应状态码
     */
    private Integer code;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 成功响应（无数据）
     *
     * @param <T> 响应数据类型
     * @return 成功响应结果
     */
    public static <T> RespResult<T> success() {
        return success(null);
    }

    /**
     * 成功响应（带数据）
     *
     * @param data 响应数据
     * @param <T>  响应数据类型
     * @return 成功响应结果
     */
    public static <T> RespResult<T> success(T data) {
        RespResult<T> result = new RespResult<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    /**
     * 成功响应（带消息和数据）
     *
     * @param message 响应消息
     * @param data    响应数据
     * @param <T>     响应数据类型
     * @return 成功响应结果
     */
    public static <T> RespResult<T> success(String message, T data) {
        RespResult<T> result = new RespResult<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    /**
     * 错误响应（默认500状态码）
     *
     * @param message 错误消息
     * @param <T>     响应数据类型
     * @return 错误响应结果
     */
    public static <T> RespResult<T> error(String message) {
        RespResult<T> result = new RespResult<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }

    /**
     * 失败响应（默认500状态码）
     *
     * @param message 失败消息
     * @param <T>     响应数据类型
     * @return 失败响应结果
     */
    public static <T> RespResult<T> fail(String message) {
        RespResult<T> result = new RespResult<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }

    /**
     * 错误响应（自定义状态码）
     *
     * @param code    状态码
     * @param message 错误消息
     * @param <T>     响应数据类型
     * @return 错误响应结果
     */
    public static <T> RespResult<T> error(Integer code, String message) {
        RespResult<T> result = new RespResult<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
