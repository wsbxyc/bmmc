package com.edu.b_f_m_share.constant;

/**
 * 错误码常量
 * 与ErrorCodeEnum配套，仅存储纯数字错误码（可选，也可仅用枚举）
 */
public class ErrorCodeConstants {

    // ====================== 通用错误（1xxx） ======================
    public static final Integer SUCCESS_CODE = 200;
    public static final Integer PARAM_ERROR_CODE = 1001;
    public static final Integer NULL_POINT_ERROR_CODE = 1002;
    public static final Integer REQUEST_METHOD_ERROR_CODE = 1003;
    public static final Integer REQUEST_PARAM_ERROR_CODE = 1004;
    public static final Integer RESOURCE_NOT_FOUND_CODE = 1005;
    public static final Integer DUPLICATE_RESOURCE_CODE = 1006;
    public static final Integer OPERATE_FAILED_CODE = 1007;

    // ====================== 用户相关错误（2xxx） ======================
    public static final Integer USER_NOT_EXIST_CODE = 2001;
    public static final Integer USER_DISABLED_CODE = 2002;
    public static final Integer PASSWORD_ERROR_CODE = 2003;
    public static final Integer TOKEN_INVALID_CODE = 2004;
    public static final Integer TOKEN_EXPIRED_CODE = 2005;
    public static final Integer USERNAME_EXIST_CODE = 2006;
    public static final Integer EMAIL_EXIST_CODE = 2007;
    public static final Integer VERIFY_CODE_ERROR_CODE = 2008;
    public static final Integer REPUTATION_LOW_CODE = 2009;
    public static final Integer NO_PERMISSION_CODE = 2010;

    // ====================== 动态相关错误（3xxx） ======================
    public static final Integer MOMENT_NOT_EXIST_CODE = 3001;
    public static final Integer MOMENT_OPERATE_FORBID_CODE = 3002;

    // ====================== 书影音作品相关错误（4xxx） ======================
    public static final Integer BOOK_NOT_EXIST_CODE = 4001;
    public static final Integer FILM_NOT_EXIST_CODE = 4002;
    public static final Integer MUSIC_NOT_EXIST_CODE = 4003;
    public static final Integer SCORE_OUT_OF_RANGE_CODE = 4004;

    // ====================== 评论/点赞/收藏相关错误（5xxx） ======================
    public static final Integer COMMENT_NOT_EXIST_CODE = 5001;
    public static final Integer LIKE_REPEAT_CODE = 5002;
    public static final Integer COLLECT_REPEAT_CODE = 5003;

    // ====================== 举报/审核相关错误（6xxx） ======================
    public static final Integer REPORT_NOT_EXIST_CODE = 6001;
    public static final Integer REPORT_AUDITED_CODE = 6002;

    // ====================== 系统内部错误（7xxx） ======================
    public static final Integer SYSTEM_ERROR_CODE = 7001;
    public static final Integer DB_ERROR_CODE = 7002;
    public static final Integer REDIS_ERROR_CODE = 7003;
    public static final Integer MAIL_SEND_ERROR_CODE = 7004;
    public static final Integer FILE_UPLOAD_ERROR_CODE = 7005;
    public static final Integer FILE_TYPE_ERROR_CODE = 7006;

}