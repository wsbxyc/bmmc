package com.edu.b_f_m_share.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 聊天消息实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    /** 消息ID */
    private Long id;

    /** 发送方用户ID */
    private Long fromUserId;

    /** 接收方用户ID */
    private Long toUserId;

    /** 消息内容 */
    private String content;

    /** 消息类型（0-文本，1-图片，2-文件） */
    private Integer messageType;
    
    /** 文件名称（文件消息时使用） */
    private String fileName;
    
    /** 文件大小（文件消息时使用） */
    private Long fileSize;

    /** 消息状态（0-未读，1-已读） */
    private Integer status;

    /** 发送时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 是否删除（0-未删除，1-已删除） */
    private Integer isDeleted;
    
    /** 是否撤回（0-未撤回，1-已撤回） */
    private Integer isWithdrawn;
    
    /** 发送方删除标记（0-未删除，1-已删除） */
    private Integer fromUserDeleted;
    
    /** 接收方删除标记（0-未删除，1-已删除） */
    private Integer toUserDeleted;
}