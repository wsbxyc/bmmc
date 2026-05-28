package com.edu.b_f_m_share.constant;

/**
 * 好友模块常量类
 */
public class FriendConstant {

    // ====================== 好友关系状态 ======================
    /** 好友关系状态：待确认 */
    public static final Integer FRIEND_STATUS_PENDING = 0;

    /** 好友关系状态：已确认 */
    public static final Integer FRIEND_STATUS_CONFIRMED = 1;

    /** 好友关系状态：已拉黑 */
    public static final Integer FRIEND_STATUS_BLOCKED = 2;

    // ====================== 好友请求状态 ======================
    /** 好友请求状态：待处理 */
    public static final Integer REQUEST_STATUS_PENDING = 0;

    /** 好友请求状态：已同意 */
    public static final Integer REQUEST_STATUS_ACCEPTED = 1;

    /** 好友请求状态：已拒绝 */
    public static final Integer REQUEST_STATUS_REJECTED = 2;

    /** 好友请求状态：已忽略 */
    public static final Integer REQUEST_STATUS_IGNORED = 3;

    // ====================== 日志信息 ======================
    /** 搜索用户日志 */
    public static final String SEARCH_USER_LOG = "搜索用户，用户ID：{}，关键词：{}，页码：{}，页大小：{}";

    /** 发送好友请求日志 */
    public static final String SEND_REQUEST_LOG = "发送好友请求，用户ID：{}，对方ID：{}，留言：{}";

    /** 处理好友请求日志 */
    public static final String HANDLE_REQUEST_LOG = "处理好友请求，用户ID：{}，请求ID：{}，操作：{}";

    /** 获取收到的好友请求日志 */
    public static final String GET_RECEIVED_LOG = "获取收到的好友请求，用户ID：{}";

    /** 获取发送的好友请求日志 */
    public static final String GET_SENT_LOG = "获取发送的好友请求，用户ID：{}";

    /** 获取好友列表日志 */
    public static final String GET_FRIEND_LIST_LOG = "获取好友列表，用户ID：{}";

    /** 删除好友日志 */
    public static final String DELETE_FRIEND_LOG = "删除好友，用户ID：{}，好友ID：{}";

    /** 拉黑好友日志 */
    public static final String BLOCK_FRIEND_LOG = "拉黑好友，用户ID：{}，好友ID：{}，操作：{}";

    /** 设置备注日志 */
    public static final String SET_REMARK_LOG = "设置好友备注，用户ID：{}，好友ID：{}，备注：{}";

    /** 获取好友详情日志 */
    public static final String GET_FRIEND_DETAIL_LOG = "获取好友详情，用户ID：{}，好友ID：{}";

    /** 检查好友关系日志 */
    public static final String CHECK_FRIEND_LOG = "检查好友关系，用户ID：{}，目标ID：{}";

    // ====================== 提示信息 ======================
    /** 搜索成功 */
    public static final String SEARCH_SUCCESS = "搜索成功";

    /** 请求发送成功 */
    public static final String REQUEST_SEND_SUCCESS = "好友请求已发送";

    /** 请求同意成功 */
    public static final String REQUEST_ACCEPT_SUCCESS = "已同意好友请求";

    /** 请求拒绝成功 */
    public static final String REQUEST_REJECT_SUCCESS = "已拒绝好友请求";

    /** 好友删除成功 */
    public static final String FRIEND_DELETE_SUCCESS = "好友删除成功";

    /** 拉黑成功 */
    public static final String BLOCK_SUCCESS = "已拉黑该好友";

    /** 取消拉黑成功 */
    public static final String UNBLOCK_SUCCESS = "已取消拉黑";

    /** 备注设置成功 */
    public static final String REMARK_SET_SUCCESS = "备注设置成功";

    /** 获取好友列表成功 */
    public static final String FRIEND_LIST_SUCCESS = "获取好友列表成功";

    /** 获取请求列表成功 */
    public static final String REQUEST_LIST_SUCCESS = "获取请求列表成功";

    // ====================== 错误信息 ======================
    /** 不能添加自己为好友 */
    public static final String CANNOT_ADD_SELF = "不能添加自己为好友";

    /** 已是好友关系 */
    public static final String ALREADY_FRIENDS = "对方已是您的好友";

    /** 请求已存在 */
    public static final String REQUEST_ALREADY_EXISTS = "已发送过好友请求，请等待对方处理";

    /** 请求不存在 */
    public static final String REQUEST_NOT_EXIST = "好友请求不存在";

    /** 无权操作 */
    public static final String NO_PERMISSION = "无权操作此请求";

    /** 好友不存在 */
    public static final String FRIEND_NOT_EXIST = "好友不存在或已解除关系";

    /** 用户不存在 */
    public static final String USER_NOT_EXIST = "用户不存在";
}