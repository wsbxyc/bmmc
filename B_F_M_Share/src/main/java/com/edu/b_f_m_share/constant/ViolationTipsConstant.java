package com.edu.b_f_m_share.constant;

/**
 * 违规内容提示常量
 */
public class ViolationTipsConstant {

    /**
     * 用户端提示
     */
    public static class User {
        public static final String PUBLISH_VIOLATION = "您的{0}包含敏感内容，需管理员审核后{1}，请耐心等待～";
        public static final String AUDIT_PASS = "您的{0}已审核通过，成功{1}！";
        public static final String AUDIT_REJECT = "您的{0}因违规未通过审核，无法{1}";
    }

    /**
     * 管理员端提示
     */
    public static class Admin {
        public static final String AUDIT_TODO_TITLE = "【含违禁词待审核】用户%s发布的%s，检测到违禁词：%s";
        public static final String AUDIT_SUCCESS = "审核成功！该{0}已【{1}】，并已通知用户";
        public static final String NO_PENDING_CONTENT = "暂无含违禁词的动态/评论需要审核";
    }
}
