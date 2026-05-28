package com.edu.b_f_m_share.constant;

/**
 * 互动模块常量
 * 包含动态、评论、点赞、收藏、消息等专属常量
 */
public class InteractionConstants {

    // ====================== 操作类型 ======================
    /** 操作类型-点赞 */
    public static final Integer OP_LIKE = 0;
    /** 操作类型-取消点赞 */
    public static final Integer OP_UNLIKE = 1;
    /** 操作类型-收藏 */
    public static final Integer OP_COLLECT = 2;
    /** 操作类型-取消收藏 */
    public static final Integer OP_UNCOLLECT = 3;
    /** 操作类型-发布动态 */
    public static final Integer OP_PUBLISH = 4;
    /** 操作类型-删除内容 */
    public static final Integer OP_DELETE = 5;
    /** 操作类型-评论 */
    public static final Integer OP_COMMENT = 6;

    // ====================== 评论类型 ======================
    /** 评论类型-动态 */
    public static final Integer COMMENT_TYPE_MOMENT = 1;
    /** 评论类型-图书 */
    public static final Integer COMMENT_TYPE_BOOK = 2;
    /** 评论类型-电影 */
    public static final Integer COMMENT_TYPE_FILM = 3;
    /** 评论类型-音乐 */
    public static final Integer COMMENT_TYPE_MUSIC = 4;

    // ====================== 动态可见性 ======================
    /** 可见性-所有人可见 */
    public static final Integer VISIBILITY_PUBLIC = 0;
    /** 可见性-好友可见 */
    public static final Integer VISIBILITY_FRIEND = 1;
    /** 可见性-仅自己可见 */
    public static final Integer VISIBILITY_PRIVATE = 2;

    // ====================== 状态常量 ======================
    /** 状态-是/已点赞/已收藏 */
    public static final Integer STATUS_YES = 1;
    /** 状态-否/未点赞/未收藏 */
    public static final Integer STATUS_NO = 0;

    // ====================== 常用提示消息 ======================
    /** 成功消息-点赞 */
    public static final String MSG_LIKE_SUCCESS = "点赞成功";
    /** 成功消息-取消点赞 */
    public static final String MSG_UNLIKE_SUCCESS = "取消点赞成功";
    /** 成功消息-收藏 */
    public static final String MSG_COLLECT_SUCCESS = "收藏成功";
    /** 成功消息-取消收藏 */
    public static final String MSG_UNCOLLECT_SUCCESS = "取消收藏成功";
    /** 成功消息-发布动态 */
    public static final String MSG_PUBLISH_SUCCESS = "动态发布成功";
    /** 成功消息-删除动态 */
    public static final String MSG_DELETE_SUCCESS = "动态删除成功";
    /** 成功消息-评论 */
    public static final String MSG_COMMENT_SUCCESS = "评论成功";
    /** 成功消息-删除评论 */
    public static final String MSG_DELETE_COMMENT_SUCCESS = "评论删除成功";
}