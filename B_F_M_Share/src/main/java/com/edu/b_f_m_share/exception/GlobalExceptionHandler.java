package com.edu.b_f_m_share.exception;

import com.edu.b_f_m_share.constant.ErrorCodeConstants;
import com.edu.b_f_m_share.vo.ResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.servlet.http.HttpServletRequest;
import java.util.Objects;

/**
 * 全局异常处理器
 * 所有异常的错误码均直接引用ErrorCodeConstants常量类，统一返回标准化ResultVO
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理自定义业务异常（核心分支）
     * 直接返回异常中定义的ErrorCodeConstants错误码和信息
     */
    @ExceptionHandler(BusinessException.class)
    public ResultVO<?> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.error("【业务异常】请求路径：{} | 错误码：{} | 异常信息：{}",
                request.getRequestURI(), e.getCode(), e.getMsg(), e);
        return ResultVO.fail(e.getCode(), e.getMsg());
    }

    /**
     * 处理参数校验异常（@Valid/@Validated注解校验失败）
     * 固定使用ErrorCodeConstants.PARAM_ERROR_CODE（1001）作为错误码
     */
    @ExceptionHandler({BindException.class, MethodArgumentNotValidException.class})
    public ResultVO<?> handleValidException(Exception e, HttpServletRequest request) {
        String errorMsg = "参数格式错误";
        // 提取具体的字段校验错误信息
        if (e instanceof BindException) {
            errorMsg = Objects.requireNonNull(((BindException) e).getFieldError()).getDefaultMessage();
        } else if (e instanceof MethodArgumentNotValidException) {
            errorMsg = Objects.requireNonNull(((MethodArgumentNotValidException) e).getFieldError()).getDefaultMessage();
        }
        log.error("【参数校验异常】请求路径：{} | 异常信息：{}", request.getRequestURI(), errorMsg, e);
        return ResultVO.fail(ErrorCodeConstants.PARAM_ERROR_CODE, errorMsg);
    }

    /**
     * 处理参数类型不匹配异常（如字符串转数字失败）
     * 固定使用ErrorCodeConstants.PARAM_ERROR_CODE（1001）作为错误码
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResultVO<?> handleTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        String errorMsg = String.format("参数[%s]类型错误，期望类型：%s",
                e.getName(), Objects.requireNonNull(e.getRequiredType()).getSimpleName());
        log.error("【参数类型异常】请求路径：{} | 异常信息：{}", request.getRequestURI(), errorMsg, e);
        return ResultVO.fail(ErrorCodeConstants.PARAM_ERROR_CODE, errorMsg);
    }

    /**
     * 处理请求方式不支持异常（如GET请求调用POST接口）
     * 固定使用ErrorCodeConstants.REQUEST_METHOD_ERROR_CODE（1003）作为错误码
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public ResultVO<?> handleMethodNotSupportedException(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        String errorMsg = String.format("请求方式[%s]不支持，当前接口支持：%s",
                e.getMethod(), e.getSupportedHttpMethods());
        log.error("【请求方式异常】请求路径：{} | 异常信息：{}", request.getRequestURI(), errorMsg, e);
        return ResultVO.fail(ErrorCodeConstants.REQUEST_METHOD_ERROR_CODE, errorMsg);
    }

    /**
     * 处理空指针异常
     * 固定使用ErrorCodeConstants.NULL_POINT_ERROR_CODE（1002）作为错误码
     */
    @ExceptionHandler(NullPointerException.class)
    public ResultVO<?> handleNullPointerException(NullPointerException e, HttpServletRequest request) {
        log.error("【空指针异常】请求路径：{} | 异常信息：{}", request.getRequestURI(), e.getMessage(), e);
        return ResultVO.fail(ErrorCodeConstants.NULL_POINT_ERROR_CODE, "系统数据异常，请联系管理员");
    }

    /**
     * 处理数据库操作异常（如SQL错误、连接失败）
     * 固定使用ErrorCodeConstants.DB_ERROR_CODE（7002）作为错误码
     */
    @ExceptionHandler(DataAccessException.class)
    public ResultVO<?> handleDbException(DataAccessException e, HttpServletRequest request) {
        log.error("【数据库异常】请求路径：{} | 异常信息：{}", request.getRequestURI(), e.getMessage(), e);
        return ResultVO.fail(ErrorCodeConstants.DB_ERROR_CODE, "数据库操作失败，请稍后重试");
    }

    /**
     * 处理Redis操作异常（如连接失败、命令执行错误）
     * 固定使用ErrorCodeConstants.REDIS_ERROR_CODE（7003）作为错误码
     */
    @ExceptionHandler(org.springframework.data.redis.RedisConnectionFailureException.class)
    public ResultVO<?> handleRedisException(org.springframework.data.redis.RedisConnectionFailureException e, HttpServletRequest request) {
        log.error("【Redis异常】请求路径：{} | 异常信息：{}", request.getRequestURI(), e.getMessage(), e);
        return ResultVO.fail(ErrorCodeConstants.REDIS_ERROR_CODE, "缓存服务异常，请稍后重试");
    }

    /**
     * 处理邮件发送异常
     * 固定使用ErrorCodeConstants.MAIL_SEND_ERROR_CODE（7004）作为错误码
     */
    @ExceptionHandler(org.springframework.mail.MailException.class)
    public ResultVO<?> handleMailException(org.springframework.mail.MailException e, HttpServletRequest request) {
        log.error("【邮件发送异常】请求路径：{} | 异常信息：{}", request.getRequestURI(), e.getMessage(), e);
        return ResultVO.fail(ErrorCodeConstants.MAIL_SEND_ERROR_CODE, "邮件发送失败，请稍后重试");
    }

    /**
     * 处理文件上传异常
     */
    @ExceptionHandler({org.springframework.web.multipart.MaxUploadSizeExceededException.class,
            org.springframework.web.multipart.MultipartException.class})
    public ResultVO<?> handleFileUploadException(Exception e, HttpServletRequest request) {
        Integer errorCode = ErrorCodeConstants.FILE_UPLOAD_ERROR_CODE; // 7005
        String errorMsg = "文件上传失败";

        if (e instanceof org.springframework.web.multipart.MaxUploadSizeExceededException) {
            errorMsg = "文件大小超出限制，请上传5MB以内的文件";
        } else if (e.getMessage() != null && e.getMessage().contains("文件类型")) {
            errorCode = ErrorCodeConstants.FILE_TYPE_ERROR_CODE; // 7006
            errorMsg = "文件类型不支持，请上传指定格式的文件";
        }

        log.error("【文件上传异常】请求路径：{} | 错误码：{} | 异常信息：{}",
                request.getRequestURI(), errorCode, errorMsg, e);
        return ResultVO.fail(errorCode, errorMsg);
    }

    /**
     * 兜底处理：捕获所有未定义的异常
     * 固定使用ErrorCodeConstants.SYSTEM_ERROR_CODE（7001）作为错误码
     */
    @ExceptionHandler(Exception.class)
    public ResultVO<?> handleGlobalException(Exception e, HttpServletRequest request) {
        log.error("【系统未知异常】请求路径：{} | 异常信息：{}", request.getRequestURI(), e.getMessage(), e);
        // 生产环境返回通用提示，避免暴露敏感信息
        String errorMsg = "系统繁忙，请稍后重试";
        return ResultVO.fail(ErrorCodeConstants.SYSTEM_ERROR_CODE, errorMsg);
    }
}