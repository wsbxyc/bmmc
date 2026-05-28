package com.edu.b_f_m_share.constant;

/**
 * 正则表达式常量
 * 包含所有输入校验的正则规则
 */
public class RegexConstants {

    /** 邮箱正则 */
    public static final String REGEX_EMAIL = "^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$";
    /** 手机号正则（宽松版） */
    public static final String REGEX_PHONE = "^1[3-9]\\d{9}$";
    /** 用户名正则（4-20位，字母/数字/下划线） */
    public static final String REGEX_USERNAME = "^\\w{4,20}$";
    /** 密码正则（6-20位，字母+数字） */
    public static final String REGEX_PASSWORD = "^[a-zA-Z0-9]{6,20}$";
    /** 中文正则（仅中文） */
    public static final String REGEX_CHINESE = "^[\\u4e00-\\u9fa5]+$";
    /** URL正则（宽松版） */
    public static final String REGEX_URL = "^(https?|ftp)://.*$";
}