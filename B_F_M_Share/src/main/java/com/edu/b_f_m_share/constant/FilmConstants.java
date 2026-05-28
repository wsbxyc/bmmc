package com.edu.b_f_m_share.constant;

/**
 * 电影模块常量
 */
public class FilmConstants {

    // ====================== 目标类型 ======================
    /** 目标类型：电影 */
    public static final Integer TARGET_TYPE_FILM = 2;

    // ====================== 榜单类型 ======================
    /** 榜单类型：高分电影 */
    public static final String CHART_TYPE_HIGH_SCORE = "high";
    /** 榜单类型：正在上映 */
    public static final String CHART_TYPE_SHOWING = "showing";
    /** 榜单类型：即将上映 */
    public static final String CHART_TYPE_COMING = "coming";

    /** 榜单名称：高分电影 */
    public static final String CHART_NAME_HIGH_SCORE = "高分电影榜";
    /** 榜单名称：正在上映 */
    public static final String CHART_NAME_SHOWING = "正在上映";
    /** 榜单名称：即将上映 */
    public static final String CHART_NAME_COMING = "即将上映";

    // ====================== 上映状态 ======================
    /** 上映状态：已下架 */
    public static final Integer RELEASE_STATUS_OFF = 0;
    /** 上映状态：正在上映 */
    public static final Integer RELEASE_STATUS_SHOWING = 1;
    /** 上映状态：即将上映 */
    public static final Integer RELEASE_STATUS_COMING = 2;

    // ====================== 用户状态 ======================
    /** 用户状态：未标记 */
    public static final Integer USER_STATUS_NONE = 0;
    /** 用户状态：想看 */
    public static final Integer USER_STATUS_WANT = 1;
    /** 用户状态：在看 */
    public static final Integer USER_STATUS_WATCHING = 2;
    /** 用户状态：看过 */
    public static final Integer USER_STATUS_WATCHED = 3;

    /** 状态描述：未标记 */
    public static final String STATUS_DESC_NONE = "未标记";
    /** 状态描述：想看 */
    public static final String STATUS_DESC_WANT = "想看";
    /** 状态描述：在看 */
    public static final String STATUS_DESC_WATCHING = "在看";
    /** 状态描述：看过 */
    public static final String STATUS_DESC_WATCHED = "看过";

    // ====================== 日志信息 ======================
    /** 获取榜单日志 */
    public static final String LOG_GET_CHART = "获取电影榜单，用户ID：{}，榜单类型：{}，页码：{}，页大小：{}";
    /** 获取详情日志 */
    public static final String LOG_GET_DETAIL = "获取电影详情，用户ID：{}，电影ID：{}";
    /** 搜索日志 */
    public static final String LOG_SEARCH = "搜索电影，用户ID：{}，关键词：{}";
    /** 获取评论列表日志 */
    public static final String LOG_GET_COMMENTS = "获取电影评论，用户ID：{}，电影ID：{}，排序：{}";
    /** 评分日志 */
    public static final String LOG_RATE = "评价电影，用户ID：{}，电影ID：{}，评分：{}，同步动态：{}";
    /** 更新状态日志 */
    public static final String LOG_UPDATE_STATUS = "更新电影状态，用户ID：{}，电影ID：{}，状态：{}";
    /** 获取状态日志 */
    public static final String LOG_GET_STATUS = "获取用户电影状态，用户ID：{}，电影ID：{}";
    /** 获取用户状态列表日志 */
    public static final String LOG_GET_USER_STATUS_LIST = "获取用户状态电影列表，用户ID：{}，状态：{}";
    /** 获取统计数据日志 */
    public static final String LOG_GET_STATS = "获取电影统计数据，用户ID：{}，电影ID：{}";

    // ====================== 提示信息 ======================
    /** 评分成功提示 */
    public static final String MSG_RATE_SUCCESS = "评价成功";
    /** 状态更新成功提示（想看） */
    public static final String MSG_STATUS_WANT_SUCCESS = "已标记为想看";
    /** 状态更新成功提示（在看） */
    public static final String MSG_STATUS_WATCHING_SUCCESS = "已标记为在看";
    /** 状态更新成功提示（看过） */
    public static final String MSG_STATUS_WATCHED_SUCCESS = "已标记为看过";
    /** 状态更新成功提示（取消标记） */
    public static final String MSG_STATUS_REMOVE_SUCCESS = "已取消标记";
}