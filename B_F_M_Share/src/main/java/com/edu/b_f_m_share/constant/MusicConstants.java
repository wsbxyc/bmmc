package com.edu.b_f_m_share.constant;

/**
 * 音乐模块常量类
 */
public class MusicConstants {

    private MusicConstants() {}

    /**
     * 榜单类型
     */
    public static final String CHART_TYPE_HOT = "hot";
    public static final String CHART_TYPE_SOAR = "soar";
    public static final String CHART_TYPE_NEW = "new";

    /**
     * 榜单名称
     */
    public static final String CHART_NAME_HOT = "热歌榜";
    public static final String CHART_NAME_SOAR = "飙升榜";
    public static final String CHART_NAME_NEW = "新歌榜";

    /**
     * 目标类型（音乐）
     * 与CommentController中的定义保持一致：0-动态，1-图书，2-电影，3-音乐
     */
    public static final Integer TARGET_TYPE_MUSIC = 3;

    /**
     * 音乐状态（对应需求：想听/在听/听过）
     */
    public static final Integer STATUS_WANT_TO_LISTEN = 1;  // 想听
    public static final Integer STATUS_LISTENING = 2;       // 在听
    public static final Integer STATUS_LISTENED = 3;        // 听过
    public static final Integer STATUS_NONE = 0;             // 未标记

    /**
     * 状态描述
     */
    public static final String STATUS_DESC_WANT = "想听";
    public static final String STATUS_DESC_LISTENING = "在听";
    public static final String STATUS_DESC_LISTENED = "听过";
    public static final String STATUS_DESC_NONE = "未标记";

    /**
     * 状态更新成功消息
     */
    public static final String MSG_STATUS_WANT_SUCCESS = "已添加到想听列表";
    public static final String MSG_STATUS_LISTENING_SUCCESS = "已标记为在听";
    public static final String MSG_STATUS_LISTENED_SUCCESS = "已标记为听过";
    public static final String MSG_STATUS_REMOVE_SUCCESS = "已移除状态标记";

    /**
     * 操作成功消息
     */
    public static final String MSG_RATE_SUCCESS = "评价发布成功";

    /**
     * 日志消息
     */
    public static final String LOG_GET_CHART = "获取音乐榜单，用户ID：{}，榜单类型：{}，页码：{}，每页条数：{}";
    public static final String LOG_GET_DETAIL = "获取音乐详情，用户ID：{}，音乐ID：{}";
    public static final String LOG_SEARCH = "搜索音乐，用户ID：{}，关键词：{}";
    public static final String LOG_GET_COMMENTS = "获取音乐评论，用户ID：{}，音乐ID：{}，排序：{}";
    public static final String LOG_RATE = "评价音乐，用户ID：{}，音乐ID：{}，评分：{}，同步动态：{}";
    public static final String LOG_UPDATE_STATUS = "更新音乐状态，用户ID：{}，音乐ID：{}，新状态：{}";
    public static final String LOG_GET_STATUS = "获取用户音乐状态，用户ID：{}，音乐ID：{}";
    public static final String LOG_GET_USER_STATUS_LIST = "获取用户状态音乐列表，用户ID：{}，状态：{}";
    public static final String LOG_GET_STATS = "获取音乐统计数据，用户ID：{}，音乐ID：{}";
}