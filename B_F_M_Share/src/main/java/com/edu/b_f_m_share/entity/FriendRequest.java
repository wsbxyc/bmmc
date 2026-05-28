package com.edu.b_f_m_share.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 好友请求实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FriendRequest {
    /** 请求ID */
    private Long id;

    /** 请求方用户ID */
    private Long fromUserId;

    /** 接收方用户ID */
    private Long toUserId;

    /** 申请留言 */
    private String message;

    /** 状态：0-待处理，1-已同意，2-已拒绝，3-已忽略 */
    private Integer status;

    /** 是否已读：0-未读，1-已读 */
    private Integer isRead;

    /** 申请时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 处理时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime handleTime;

    /** 是否删除：0-未删除，1-已删除 */
    private Integer isDeleted;
}