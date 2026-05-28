package com.edu.b_f_m_share.constant;

/**
 * 图书模块常量类
 */
public class BookConstants {

    private BookConstants() {}

    /**
     * 榜单类型
     */
    public static final String CHART_TYPE_HIGH_SCORE = "high";  // 高分图书
    public static final String CHART_TYPE_RECOMMEND = "recommend";  // 推荐书籍

    /**
     * 榜单名称
     */
    public static final String CHART_NAME_HIGH_SCORE = "高分图书榜";
    public static final String CHART_NAME_RECOMMEND = "推荐书籍榜";

    /**
     * 目标类型（图书）
     * 与CommentController中的定义保持一致：0-动态，1-图书，2-电影，3-音乐
     */
    public static final Integer TARGET_TYPE_BOOK = 1;

    /**
     * 图书状态（想读/在读/读过）
     */
    public static final Integer STATUS_WANT_TO_READ = 1;  // 想读
    public static final Integer STATUS_READING = 2;       // 在读
    public static final Integer STATUS_READ = 3;          // 读过
    public static final Integer STATUS_NONE = 0;          // 未标记

    /**
     * 状态描述
     */
    public static final String STATUS_DESC_WANT = "想读";
    public static final String STATUS_DESC_READING = "在读";
    public static final String STATUS_DESC_READ = "读过";
    public static final String STATUS_DESC_NONE = "未标记";

    /**
     * 状态更新成功消息
     */
    public static final String MSG_STATUS_WANT_SUCCESS = "已添加到想读列表";
    public static final String MSG_STATUS_READING_SUCCESS = "已标记为在读";
    public static final String MSG_STATUS_READ_SUCCESS = "已标记为读过";
    public static final String MSG_STATUS_REMOVE_SUCCESS = "已移除状态标记";

    /**
     * 操作成功消息
     */
    public static final String MSG_RATE_SUCCESS = "评价发布成功";

    /**
     * 日志消息
     */
    public static final String LOG_GET_CHART = "获取图书榜单，用户ID：{}，榜单类型：{}，页码：{}，每页条数：{}";
    public static final String LOG_GET_DETAIL = "获取图书详情，用户ID：{}，图书ID：{}";
    public static final String LOG_SEARCH = "搜索图书，用户ID：{}，关键词：{}";
    public static final String LOG_GET_COMMENTS = "获取图书评论，用户ID：{}，图书ID：{}，排序：{}";
    public static final String LOG_RATE = "评价图书，用户ID：{}，图书ID：{}，评分：{}，同步动态：{}";
    public static final String LOG_UPDATE_STATUS = "更新图书状态，用户ID：{}，图书ID：{}，新状态：{}";
    public static final String LOG_GET_STATUS = "获取用户图书状态，用户ID：{}，图书ID：{}";
    public static final String LOG_GET_USER_STATUS_LIST = "获取用户状态图书列表，用户ID：{}，状态：{}";
    public static final String LOG_GET_STATS = "获取图书统计数据，用户ID：{}，图书ID：{}";
}