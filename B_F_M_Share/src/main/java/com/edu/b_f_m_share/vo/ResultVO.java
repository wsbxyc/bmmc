package com.edu.b_f_m_share.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResultVO<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 响应状态码：
     * 1 = 操作成功
     * 0 = 通用失败
     * 其他数字（如 10000、10001）= 特定业务失败
     */
    private Integer code;

    /**
     * 响应消息：
     * 成功时可返回自定义提示，失败时返回具体错误提示
     */
    private String msg;

    /**
     * 响应数据：
     * 成功时返回业务数据，失败时为 null
     */
    private T data;

    /**
     * 成功响应（不带业务数据，默认成功消息）
     */
    public static <T> ResultVO<T> success() {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(1);
        result.setMsg("操作成功");
        result.setData(null);
        return result;
    }

    /**
     * 成功响应（带业务数据，默认成功消息）
     */
    public static <T> ResultVO<T> success(T object) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(1);
        result.setMsg("操作成功");
        result.setData(object);
        return result;
    }

    /**
     * 成功响应（带业务数据+自定义成功消息）
     */
    public static <T> ResultVO<T> success(T object, String msg) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(1);
        result.setMsg(msg);
        result.setData(object);
        return result;
    }

    /**
     * 成功响应（不带业务数据+自定义成功消息）
     */
    public static <T> ResultVO<T> success(String msg) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(1);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }

    /**
     * 失败响应（带自定义错误消息，默认错误码 0）
     */
    public static <T> ResultVO<T> fail(String msg) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(0);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }

    /**
     * 失败响应（带自定义错误码+错误消息）
     */
    public static <T> ResultVO<T> fail(Integer code, String msg) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(code);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }
}