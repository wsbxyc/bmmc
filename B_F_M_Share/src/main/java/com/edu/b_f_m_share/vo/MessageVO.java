package com.edu.b_f_m_share.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 消息VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageVO {
    // 消息ID
    private Long messageId;
    // 发送用户ID
    private Long sendUserId;
    // 发送用户名
    private String sendUsername;
    // 接收用户ID
    private Long receiveUserId;
    // 接收用户名
    private String receiveUsername;
    // 消息内容
    private String messageContent;
    // 发送时间
    private LocalDateTime sendTime;
    // 是否已读：0-未读，1-已读
    private Integer isRead;
}
