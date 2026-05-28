package com.edu.b_f_m_share.constant;

/**
 * 邮件模块常量
 * 包含邮件发送相关的常量配置
 */
public class EmailConstant {

    /**
     * 私有构造函数，防止实例化
     */
    private EmailConstant() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    // ====================== 邮件模板路径 ======================
    /** 邮件HTML内容路径 - resources目录下 */
    public static final String EMAIL_HTML_CONTENT_PATH = "static/email.html";

    /** 邮件HTML支付成功路径 */
    public static final String EMAIL_HTML_PAY_SUCCESS_PATH = "static/pay.html";

    // ====================== 邮件主题和标题 ======================
    /** 验证码邮件完整主题 */
    public static final String VERIFICATION_CODE_SUBJECT = "【书影音足迹】邮箱验证码";

    /** 应用名称 */
    public static final String APP_NAME = "书影音足迹";

    /** 邮件主题-验证码邮件 */
    public static final String EMAIL_SUBJECT = "验证码邮件";

    /** 邮件标题-注册验证码 */
    public static final String EMAIL_TITLE = "注册验证码";

    /** 邮件标题-英语 */
    public static final String EMAIL_TITLE_ENGLISH = "KUN-API Open Interface Platform";

    // ====================== 平台信息 ======================
    /** 平台负责人 */
    public static final String PLATFORM_RESPONSIBLE_PERSON = "温情";

    /** 平台地址 */
    public static final String PLATFORM_ADDRESS = "<a href='http://XXXXXXXXXX/'>请联系我们</a>";

    /** 平台URL地址 */
    public static final String PATH_ADDRESS = "'http://XXXXXXXXXXXX/'";

    // ====================== 邮件内容占位符 ======================
    /** 验证码占位符 */
    public static final String PLACEHOLDER_CAPTCHA = "{0}";

    /** 应用名称占位符1 */
    public static final String PLACEHOLDER_APP_NAME_1 = "{1}";

    /** 应用名称占位符2 */
    public static final String PLACEHOLDER_APP_NAME_2 = "{2}";

    /** 邮件说明占位符 */
    public static final String PLACEHOLDER_DESCRIPTION = "{3}";

    /** 忽略说明占位符 */
    public static final String PLACEHOLDER_IGNORE = "{4}";

    /** 默认邮件说明 */
    public static final String DEFAULT_DESCRIPTION = "这是一封验证码邮件，请勿转发。";

    /** 默认忽略说明 */
    public static final String DEFAULT_IGNORE = "请忽略此邮件。";
}
