package com.edu.b_f_m_share.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 聊天消息视图对象
 */
@Data
@ApiModel(value = "聊天消息")
public class ChatMessageVO {

    @ApiModelProperty(value = "消息ID")
    private Long id;

    @ApiModelProperty(value = "发送方用户ID")
    private Long fromUserId;

    @ApiModelProperty(value = "发送方用户名")
    private String fromUserName;

    @ApiModelProperty(value = "发送方头像")
    private String fromUserAvatar;

    @ApiModelProperty(value = "接收方用户ID")
    private Long toUserId;

    @ApiModelProperty(value = "接收方用户名")
    private String toUserName;

    @ApiModelProperty(value = "消息内容")
    private String content;

    @ApiModelProperty(value = "消息类型（0-文本，1-图片，2-文件）")
    private Integer messageType;
    
    @ApiModelProperty(value = "文件名称（文件消息时使用）")
    private String fileName;
    
    @ApiModelProperty(value = "文件大小（文件消息时使用）")
    private Long fileSize;

    @ApiModelProperty(value = "消息状态（0-未读，1-已读）")
    private Integer status;

    @ApiModelProperty(value = "发送时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "发送时间格式化（用于显示）")
    private String createTimeStr;
    
    @ApiModelProperty(value = "是否撤回（0-未撤回，1-已撤回）")
    private Integer isWithdrawn;
    
    @ApiModelProperty(value = "发送方删除标记（0-未删除，1-已删除）")
    private Integer fromUserDeleted;
    
    @ApiModelProperty(value = "接收方删除标记（0-未删除，1-已删除）")
    private Integer toUserDeleted;
    
    @ApiModelProperty(value = "是否可以撤回")
    private Boolean canWithdraw;
}