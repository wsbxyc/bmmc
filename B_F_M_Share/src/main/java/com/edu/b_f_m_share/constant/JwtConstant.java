package com.edu.b_f_m_share.constant;

/**
 * JWT相关常量
 */
public class JwtConstant {
    /**
     * JWT密钥
     */
    public static final String SECRET = "b_f_m_share_secret_key_2024_spring_boot_project_java_jwt";

    /**
     * token过期时间（毫秒）- 7天
     */
    public static final long EXPIRATION = 7 * 24 * 60 * 60 * 1000;

    /**
     * token请求头名称
     */
    public static final String TOKEN_HEADER = "Authorization";

    /**
     * token前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * token中存放用户ID的字段名
     */
    public static final String CLAIM_USER_ID = "userId";

    /**
     * token中存放用户邮箱的字段名
     */
    public static final String CLAIM_EMAIL = "email";
}