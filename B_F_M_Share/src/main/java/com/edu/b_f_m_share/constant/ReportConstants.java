package com.edu.b_f_m_share.constant;

/**
 * 月度报告常量类
 */
public class ReportConstants {

    private ReportConstants() {}

    /**
     * 目标类型
     */
    public static final Integer TARGET_TYPE_BOOK = 1;
    public static final Integer TARGET_TYPE_FILM = 2;
    public static final Integer TARGET_TYPE_MUSIC = 3;

    /**
     * 状态类型
     */
    public static final Integer STATUS_FINISHED = 3;  // 已完成（读过/看过/听过）
    public static final Integer STATUS_DOING = 2;     // 进行中（在读/在看/在听）
    public static final Integer STATUS_WANT = 1;      // 想（想读/想看/想听）

    /**
     * 报告标题模板
     */
    public static final String TITLE_TEMPLATE = "%d年%d月书影音足迹报告";

    /**
     * 总结语模板
     */
    public static final String CONCLUSION_ACTIVE = "这个月你非常活跃，共完成了%d部作品，继续加油！";
    public static final String CONCLUSION_MODERATE = "这个月你保持了良好的阅读观影习惯，共完成了%d部作品。";
    public static final String CONCLUSION_QUIET = "这个月你度过了相对安静的一个月，完成了%d部作品，期待下个月更精彩！";
    public static final String CONCLUSION_EMPTY = "这个月你没有留下书影音足迹，快去发现一些好作品吧！";

    /**
     * 日志消息
     */
    public static final String LOG_GENERATE_REPORT = "生成月度报告，用户ID：{}，年份：{}，月份：{}";
    public static final String LOG_GET_REPORT = "获取月度报告，用户ID：{}，报告ID：{}";
    public static final String LOG_GET_REPORT_LIST = "获取月度报告列表，用户ID：{}，年份：{}，月份：{}";
    public static final String LOG_DELETE_REPORT = "删除月度报告，用户ID：{}，报告ID：{}";
    public static final String LOG_GET_LATEST_REPORT = "获取最新月度报告，用户ID：{}";
    public static final String LOG_GET_REPORT_STATS = "获取报告统计数据，用户ID：{}，年份：{}";

    /**
     * 缓存Key前缀
     */
    public static final String CACHE_KEY_PREFIX = "report:";
    public static final String CACHE_KEY_LATEST = "report:latest:";
    public static final String CACHE_KEY_LIST = "report:list:";

    /**
     * 缓存过期时间（分钟）
     */
    public static final int CACHE_EXPIRE_MINUTES = 60;

    /**
     * 成功消息
     */
    public static final String MSG_GENERATE_SUCCESS = "报告生成成功";
    public static final String MSG_DELETE_SUCCESS = "报告删除成功";
}