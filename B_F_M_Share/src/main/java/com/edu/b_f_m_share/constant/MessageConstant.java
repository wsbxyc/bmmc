package com.edu.b_f_m_share.constant;

/**
 * 消息常量类
 */
public class MessageConstant {
    // 验证码相关
    public static final String VERIFICATION_CODE_CONTENT = "您的验证码为：%s，10分钟内有效，请妥善保管，切勿泄露给他人！";
    public static final String VERIFICATION_CODE_ERROR = "验证码错误或已过期";
    public static final String CAPTCHA_SEND_FAIL = "验证码获取失败，请稍后重试";

    // 注册相关
    public static final String EMAIL_FORMAT_ERROR = "邮箱格式不正确";
    public static final String USERNAME_EXIST = "用户名已存在";
    public static final String EMAIL_EXIST = "邮箱已存在";
    public static final String PASSWORD_NOT_MATCH = "两次输入密码不一致";
    public static final String USER_REGISTER_LOG = "用户注册：用户名=%s，邮箱=%s";

    // 登录相关
    public static final String EMAIL_NOT_EXIST = "邮箱不存在";
    public static final String PASSWORD_ERROR = "密码错误";
    public static final String ACCOUNT_DISABLED = "账户已被禁用，禁用结束时间：%s";
    public static final String USER_LOGIN_LOG = "用户登录：邮箱=%s";

    // 个人信息相关
    public static final String USER_NOT_EXIST = "用户不存在或已删除";
    public static final String UPDATE_PASSWORD_LOG = "修改登录密码：邮箱=%s";
    public static final String OLD_PASSWORD_ERROR = "原密码错误";

    // 退出登录相关
    public static final String USER_LOGOUT_LOG = "用户退出登录";

    // ====================== Token相关 ======================
    /** Token无效或已过期 */
    public static final String TOKEN_INVALID = "登录状态已过期，请重新登录";

    /** Token黑名单 */
    public static final String TOKEN_BLACKLISTED = "Token已被列入黑名单";

    // ====================== 聊天相关常量 ======================
    /** 消息发送成功 */
    public static final String MESSAGE_SEND_SUCCESS = "消息发送成功";

    /** 消息标记已读成功 */
    public static final String MESSAGE_READ_SUCCESS = "消息已标记为已读";

    /** 消息删除成功 */
    public static final String MESSAGE_DELETE_SUCCESS = "聊天记录删除成功";

    /** 获取聊天记录成功 */
    public static final String MESSAGE_HISTORY_SUCCESS = "获取聊天记录成功";

    /** 获取聊天列表成功 */
    public static final String CHAT_LIST_SUCCESS = "获取聊天列表成功";

    /** 获取未读消息成功 */
    public static final String UNREAD_COUNT_SUCCESS = "获取未读消息成功";

    /** 好友在线状态 */
    public static final String FRIEND_ONLINE = "在线";

    /** 好友离线状态 */
    public static final String FRIEND_OFFLINE = "离线";

    /** 发送消息日志 */
    public static final String SEND_MESSAGE_LOG = "发送消息，用户ID：{}，接收方：{}，内容：{}";

    /** 获取聊天记录日志 */
    public static final String GET_HISTORY_LOG = "获取聊天历史记录，用户ID：{}，好友ID：{}";

    /** 获取聊天列表日志 */
    public static final String GET_CHAT_LIST_LOG = "获取聊天列表，用户ID：{}";

    /** 获取未读消息日志 */
    public static final String GET_UNREAD_LOG = "获取未读消息数量，用户ID：{}";

    /** 标记已读日志 */
    public static final String MARK_READ_LOG = "标记消息为已读，用户ID：{}，好友ID：{}";

    /** 删除聊天记录日志 */
    public static final String DELETE_HISTORY_LOG = "删除聊天记录，用户ID：{}，好友ID：{}";

    /** 获取在线状态日志 */
    public static final String GET_ONLINE_STATUS_LOG = "获取好友在线状态，用户ID：{}，好友ID：{}";

    /** 长轮询连接日志 */
    public static final String LONG_POLLING_CONNECT_LOG = "长轮询连接，用户ID：{}，最后消息ID：{}";

    /** 长轮询超时日志 */
    public static final String LONG_POLLING_TIMEOUT_LOG = "长轮询超时，用户ID：{}";

    /** 长轮询新消息日志 */
    public static final String LONG_POLLING_NEW_MESSAGE_LOG = "长轮询收到新消息，用户ID：{}，消息数：{}";
}