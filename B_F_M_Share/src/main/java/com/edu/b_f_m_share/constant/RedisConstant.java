package com.edu.b_f_m_share.constant;

/**
 * Redis相关常量
 */
public class RedisConstant {
    // ====================== 验证码相关 ======================
    /** 验证码缓存前缀 */
    public static final String CAPTCHA_PREFIX = "b_f_m_share:captcha:";

    /** 验证码过期时间（分钟） */
    public static final long CAPTCHA_EXPIRE_MINUTES = 5;

    // ====================== Token黑名单相关 ======================
    /** token黑名单前缀 */
    public static final String TOKEN_BLACKLIST_PREFIX = "blacklist:token:";

    // ====================== 动态模块Redis常量 ======================
    /** 动态点赞数缓存前缀 */
    public static final String MOMENT_LIKE_PREFIX = "moment:like:";

    /** 动态收藏数缓存前缀 */
    public static final String MOMENT_COLLECT_PREFIX = "moment:collect:";

    /** 用户点赞记录前缀（记录用户对哪些动态点过赞） */
    public static final String USER_LIKE_PREFIX = "user:like:";

    /** 用户收藏记录前缀（记录用户对哪些动态收藏过） */
    public static final String USER_COLLECT_PREFIX = "user:collect:";

    /** 热点动态缓存前缀 */
    public static final String HOT_MOMENT_PREFIX = "hot:moment:";

    /** 好友列表缓存前缀 */
    public static final String FRIEND_LIST_PREFIX = "friend:list:";

    /** 缓存过期时间（1小时）- 分钟为单位 */
    public static final long ONE_HOUR = 60;

    /** 缓存过期时间（1天）- 分钟为单位 */
    public static final long ONE_DAY = 60 * 24;

    /** 缓存过期时间（7天）- 分钟为单位 */
    public static final long ONE_WEEK = 60 * 24 * 7;
    /**
     * 评论计数缓存前缀
     */
    public static final String COMMENT_COUNT_PREFIX = "comment:count:";

    /**
     * 评论点赞缓存前缀
     */
    public static final String COMMENT_LIKE_PREFIX = "comment:like:";

    /**
     * 用户评论点赞记录前缀
     */
    public static final String USER_COMMENT_LIKE_PREFIX = "user:comment:like:";

    /**
     * 评论缓存过期时间（1天）
     */
    public static final Long COMMENT_CACHE_EXPIRE = 60 * 24L;

    // ========== 音乐模块相关 ==========
    // 音乐榜单缓存前缀
    public static final String MUSIC_CHART_PREFIX = "music:chart:";
    // 音乐详情缓存前缀
    public static final String MUSIC_DETAIL_PREFIX = "music:detail:";
    // 音乐搜索缓存前缀
    public static final String MUSIC_SEARCH_PREFIX = "music:search:";
    // 音乐评论缓存前缀
    public static final String MUSIC_COMMENT_PREFIX = "music:comment:";
    // 音乐播放计数前缀
    public static final String MUSIC_PLAY_COUNT_PREFIX = "music:play:count:";
    // 用户播放记录前缀
    public static final String MUSIC_USER_PLAY_PREFIX = "music:user:play:";
// ====================== 图书模块Redis常量 ======================
    /** 图书榜单缓存前缀 */
    public static final String BOOK_CHART_PREFIX = "book:chart:";

    /** 图书详情缓存前缀 */
    public static final String BOOK_DETAIL_PREFIX = "book:detail:";

    /** 图书搜索缓存前缀 */
    public static final String BOOK_SEARCH_PREFIX = "book:search:";

    /** 图书评论缓存前缀 */
    public static final String BOOK_COMMENT_PREFIX = "book:comment:";

    /** 图书缓存过期时间（10分钟） */
    public static final long BOOK_CACHE_EXPIRE_MINUTES = 10;

    /** 图书详情缓存过期时间（30分钟） */
    public static final long BOOK_DETAIL_EXPIRE_MINUTES = 30;

    /** 搜索缓存过期时间（5分钟） */
    public static final long BOOK_SEARCH_EXPIRE_MINUTES = 5;
    // ====================== 电影模块Redis常量 ======================
    /** 电影榜单缓存前缀 */
    public static final String FILM_CHART_PREFIX = "film:chart:";

    /** 电影详情缓存前缀 */
    public static final String FILM_DETAIL_PREFIX = "film:detail:";

    /** 电影搜索缓存前缀 */
    public static final String FILM_SEARCH_PREFIX = "film:search:";

    /** 电影评论缓存前缀 */
    public static final String FILM_COMMENT_PREFIX = "film:comment:";

    /** 电影缓存过期时间（10分钟） */
    public static final long FILM_CACHE_EXPIRE_MINUTES = 10;

    /** 电影详情缓存过期时间（30分钟） */
    public static final long FILM_DETAIL_EXPIRE_MINUTES = 30;

    /** 电影搜索缓存过期时间（5分钟） */
    public static final long FILM_SEARCH_EXPIRE_MINUTES = 5;

    // ====================== 聊天模块Redis常量 ======================
    /** 用户在线状态前缀 */
    public static final String USER_ONLINE_PREFIX = "user:online:";

    /** 用户在线状态过期时间（5分钟） */
    public static final long USER_ONLINE_EXPIRE_MINUTES = 5;

    /** 用户最后活跃时间前缀 */
    public static final String USER_LAST_ACTIVE_PREFIX = "user:lastactive:";

    /** 长轮询等待队列前缀 */
    public static final String LONG_POLLING_QUEUE_PREFIX = "longpolling:queue:";

    /** 长轮询等待锁前缀 */
    public static final String LONG_POLLING_LOCK_PREFIX = "longpolling:lock:";

    /** 长轮询等待超时时间（30秒） */
    public static final long LONG_POLLING_TIMEOUT_SECONDS = 30;
    /**
     * 动态相关缓存前缀
     */
    public static final String MOMENT_USER_PREFIX = "moment:user:";
    public static final String MOMENT_FOLLOW_PREFIX = "moment:follow:";

    // ====================== 管理端相关 ======================
    /** 管理员Token前缀 */
    public static final String ADMIN_TOKEN_PREFIX = "admin:token:";
    /** 管理员Token过期时间（2小时） */
    public static final long ADMIN_TOKEN_EXPIRE_MINUTES = 120;

    /** 管理端首页统计缓存 */
    public static final String ADMIN_STATS_KEY = "admin:stats";
    /** 统计缓存过期时间（10分钟） */
    public static final long ADMIN_STATS_EXPIRE_MINUTES = 10;

    /** 禁用用户列表缓存 */
    public static final String BANNED_USER_LIST_KEY = "admin:banned:users";
}