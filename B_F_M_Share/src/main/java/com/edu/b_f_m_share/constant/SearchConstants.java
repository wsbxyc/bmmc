package com.edu.b_f_m_share.constant;

/**
 * 搜索模块常量
 */
public class SearchConstants {

    // ====================== Redis键 ======================
    /** 热门搜索Redis键 */
    public static final String REDIS_HOT_SEARCH_KEY = "search:hot";

    /** 用户搜索历史Redis键前缀 */
    public static final String REDIS_SEARCH_HISTORY_KEY = "search:history:";

    // ====================== 配置常量 ======================
    /** 最大搜索历史记录数 */
    public static final int MAX_SEARCH_HISTORY = 20;

    /** 热门搜索词数量 */
    public static final int HOT_SEARCH_SIZE = 10;

    // ====================== 日志信息 ======================
    /** 获取搜索建议日志 */
    public static final String LOG_GET_SUGGESTIONS = "获取搜索建议，用户ID：{}，关键词：{}";

    /** 搜索日志 */
    public static final String LOG_SEARCH = "统一搜索，用户ID：{}，关键词：{}，页码：{}，页大小：{}";

    /** 获取热门搜索日志 */
    public static final String LOG_GET_HOT = "获取热门搜索词，用户ID：{}";

    /** 获取搜索历史日志 */
    public static final String LOG_GET_HISTORY = "获取搜索历史，用户ID：{}";

    /** 清除搜索历史日志 */
    public static final String LOG_CLEAR_HISTORY = "清除搜索历史，用户ID：{}";

    // ====================== 提示信息 ======================
    /** 清除历史成功提示 */
    public static final String MSG_CLEAR_HISTORY_SUCCESS = "搜索历史已清除";
}