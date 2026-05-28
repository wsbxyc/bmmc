package com.edu.b_f_m_share.exception;

import com.edu.b_f_m_share.constant.ErrorCodeConstants;
import lombok.Getter;

/**
 * 自定义业务异常
 * 所有错误码均关联ErrorCodeConstants常量类，统一异常码体系
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 错误码（直接引用ErrorCodeConstants中的常量） */
    private final Integer code;
    /** 错误信息 */
    private final String msg;

    /**
     * 基础构造：指定错误码和信息
     * @param code 错误码（ErrorCodeConstants中的常量）
     * @param msg 错误信息
     */
    public BusinessException(Integer code, String msg) {
        super(msg);
        this.code = code;
        this.msg = msg;
    }

    /**
     * 静态构造：快速创建业务异常（简化调用）
     * @param errorCode 错误码（ErrorCodeConstants中的常量）
     * @param customMsg 自定义错误信息
     * @return BusinessException
     */
    public static BusinessException of(Integer errorCode, String customMsg) {
        return new BusinessException(errorCode, customMsg);
    }

    // ====================== 通用异常快捷构造方法 ======================
    /**
     * 参数错误异常（复用ErrorCodeConstants.PARAM_ERROR_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException paramError(String msg) {
        return new BusinessException(ErrorCodeConstants.PARAM_ERROR_CODE, msg);
    }

    /**
     * 资源不存在异常（复用ErrorCodeConstants.RESOURCE_NOT_FOUND_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException resourceNotFound(String msg) {
        return new BusinessException(ErrorCodeConstants.RESOURCE_NOT_FOUND_CODE, msg);
    }

    /**
     * 无权限异常（复用ErrorCodeConstants.NO_PERMISSION_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException noPermission(String msg) {
        return new BusinessException(ErrorCodeConstants.NO_PERMISSION_CODE, msg);
    }

    /**
     * 操作失败异常（复用ErrorCodeConstants.OPERATE_FAILED_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException operateFailed(String msg) {
        return new BusinessException(ErrorCodeConstants.OPERATE_FAILED_CODE, msg);
    }

    /**
     * 重复资源异常（复用ErrorCodeConstants.DUPLICATE_RESOURCE_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException duplicateResource(String msg) {
        return new BusinessException(ErrorCodeConstants.DUPLICATE_RESOURCE_CODE, msg);
    }

    // ====================== 用户模块快捷构造方法 ======================
    /**
     * 用户不存在异常（复用ErrorCodeConstants.USER_NOT_EXIST_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException userNotExist(String msg) {
        return new BusinessException(ErrorCodeConstants.USER_NOT_EXIST_CODE, msg);
    }

    /**
     * 密码错误异常（复用ErrorCodeConstants.PASSWORD_ERROR_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException passwordError(String msg) {
        return new BusinessException(ErrorCodeConstants.PASSWORD_ERROR_CODE, msg);
    }

    /**
     * Token无效异常（复用ErrorCodeConstants.TOKEN_INVALID_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException tokenInvalid(String msg) {
        return new BusinessException(ErrorCodeConstants.TOKEN_INVALID_CODE, msg);
    }

    /**
     * 验证码错误异常（复用ErrorCodeConstants.VERIFY_CODE_ERROR_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException verifyCodeError(String msg) {
        return new BusinessException(ErrorCodeConstants.VERIFY_CODE_ERROR_CODE, msg);
    }

    // ====================== 作品模块快捷构造方法 ======================
    /**
     * 图书不存在异常（复用ErrorCodeConstants.BOOK_NOT_EXIST_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException bookNotExist(String msg) {
        return new BusinessException(ErrorCodeConstants.BOOK_NOT_EXIST_CODE, msg);
    }

    /**
     * 评分超出范围异常（复用ErrorCodeConstants.SCORE_OUT_OF_RANGE_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException scoreOutOfRange(String msg) {
        return new BusinessException(ErrorCodeConstants.SCORE_OUT_OF_RANGE_CODE, msg);
    }

    // ====================== 互动模块快捷构造方法 ======================
    /**
     * 重复点赞异常（复用ErrorCodeConstants.LIKE_REPEAT_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException likeRepeat(String msg) {
        return new BusinessException(ErrorCodeConstants.LIKE_REPEAT_CODE, msg);
    }

    /**
     * 重复收藏异常（复用ErrorCodeConstants.COLLECT_REPEAT_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException collectRepeat(String msg) {
        return new BusinessException(ErrorCodeConstants.COLLECT_REPEAT_CODE, msg);
    }

    // ====================== 系统异常快捷构造方法 ======================
    /**
     * 系统内部异常（复用ErrorCodeConstants.SYSTEM_ERROR_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException systemError(String msg) {
        return new BusinessException(ErrorCodeConstants.SYSTEM_ERROR_CODE, msg);
    }

    /**
     * 文件上传异常（复用ErrorCodeConstants.FILE_UPLOAD_ERROR_CODE）
     * @param msg 自定义提示信息
     * @return BusinessException
     */
    public static BusinessException fileUploadError(String msg) {
        return new BusinessException(ErrorCodeConstants.FILE_UPLOAD_ERROR_CODE, msg);
    }
}