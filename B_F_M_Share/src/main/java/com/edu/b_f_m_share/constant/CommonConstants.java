package com.edu.b_f_m_share.constant;

/**
 * 通用基础常量
 * 包含所有模块共用的基础状态、分页、时间等常量
 */
public class CommonConstants {

    // ====================== 通用状态常量 ======================
    /** 逻辑删除-未删除 */
    public static final Integer DELETED_NO = 0;
    /** 逻辑删除-已删除 */
    public static final Integer DELETED_YES = 1;

    /** 状态-正常/启用 */
    public static final Integer STATUS_NORMAL = 0;
    /** 状态-禁用/异常 */
    public static final Integer STATUS_DISABLE = 1;

    /** 公开状态-公开 */
    public static final Integer PUBLIC_YES = 0;
    /** 公开状态-仅自己可见 */
    public static final Integer PUBLIC_NO = 1;

    /** 同步动态-同步 */
    public static final Integer SYNC_MOMENT_YES = 1;
    /** 同步动态-不同步 */
    public static final Integer SYNC_MOMENT_NO = 0;

    /** 已读状态-未读 */
    public static final Integer READ_NO = 0;
    /** 已读状态-已读 */
    public static final Integer READ_YES = 1;

    // ====================== 分页常量 ======================
    /** 分页默认页码 */
    public static final Integer DEFAULT_PAGE_NUM = 1;
    /** 分页默认条数 */
    public static final Integer DEFAULT_PAGE_SIZE = 10;
    /** 最大分页条数 */
    public static final Integer MAX_PAGE_SIZE = 50;

    // ====================== 排序常量 ======================
    /** 排序方式-升序 */
    public static final Integer SORT_TYPE_ASC = 0;
    /** 排序方式-降序 */
    public static final Integer SORT_TYPE_DESC = 1;

    // ====================== 过期时间常量（单位：秒） ======================
    /** Redis缓存默认过期时间-1小时 */
    public static final Long REDIS_DEFAULT_EXPIRE = 3600L;
    /** 验证码过期时间-5分钟 */
    public static final Long VERIFY_CODE_EXPIRE = 5 * 60L;
    /** Token过期时间-2小时 */
    public static final Long TOKEN_EXPIRE = 2 * 3600L;
}
