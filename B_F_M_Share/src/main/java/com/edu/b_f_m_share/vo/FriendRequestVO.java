package com.edu.b_f_m_share.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 好友请求VO
 */
@Data
@ApiModel(value = "好友请求信息")
public class FriendRequestVO {

    @ApiModelProperty(value = "请求ID")
    private Long id;

    @ApiModelProperty(value = "请求方用户ID")
    private Long fromUserId;

    @ApiModelProperty(value = "请求方用户名")
    private String fromUsername;



    @ApiModelProperty(value = "请求方头像")
    private String fromAvatar;

    @ApiModelProperty(value = "接收方用户ID")
    private Long toUserId;

    @ApiModelProperty(value = "接收方用户名")
    private String toUsername;

    @ApiModelProperty(value = "接收方头像")
    private String toAvatar;

    @ApiModelProperty(value = "申请留言")
    private String message;

    @ApiModelProperty(value = "状态：0-待处理，1-已同意，2-已拒绝，3-已忽略")
    private Integer status;

    @ApiModelProperty(value = "状态描述")
    private String statusDesc;

    @ApiModelProperty(value = "是否已读")
    private Boolean isRead;

    @ApiModelProperty(value = "申请时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "处理时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime handleTime;
}