package com.edu.b_f_m_share.vo;

import com.edu.b_f_m_share.constant.InteractionConstants;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 动态VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MomentVO {
    // 动态ID
    private Long momentId;
    // 发布用户ID
    private Long id;
    // 发布用户名
    private String username;
    // 发布用户头像
    private String userAvatar;
    // 动态内容
    private String content;
    // 动态图片（多个用逗号分隔）
    private String images;
    // 可见性：0-所有人可见，1-好友可见，2-仅自己可见
    private Integer visibility;
    // 评论数（新增字段）
    private Integer commentCount;
    // 点赞数
    private Integer likeCount;
    // 收藏数
    private Integer collectCount;
    // 发布时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime publishTime;
    // 更新时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime updateTime;
    // 当前用户是否点赞
    private Boolean isLiked;
    // 当前用户是否收藏
    private Boolean isCollected;
    // 当前用户是否有权限查看
    private Boolean hasPermission;
    // 审核状态：0=待审核，1=已通过，2=已驳回
    private Integer auditStatus;

    /**
     * 获取可见性描述
     */
    public String getVisibilityDesc() {
        switch (visibility) {
            case 0: return "所有人可见";
            case 1: return "好友可见";
            case 2: return "仅自己可见";
            default: return "未知";
        }
    }

    /**
     * 判断是否为所有人可见
     */
    public boolean isPublic() {
        return InteractionConstants.VISIBILITY_PUBLIC.equals(visibility);
    }

    /**
     * 判断是否为好友可见
     */
    public boolean isFriendOnly() {
        return InteractionConstants.VISIBILITY_FRIEND.equals(visibility);
    }

    /**
     * 判断是否为仅自己可见
     */
    public boolean isPrivate() {
        return InteractionConstants.VISIBILITY_PRIVATE.equals(visibility);
    }
}