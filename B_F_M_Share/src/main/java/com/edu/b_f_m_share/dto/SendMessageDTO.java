package com.edu.b_f_m_share.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 发送消息DTO
 */
@Data
@ApiModel(value = "发送消息参数")
public class SendMessageDTO {

    @NotNull(message = "接收方用户ID不能为空")
    @ApiModelProperty(value = "接收方用户ID", required = true, example = "2")
    private Long toUserId;

    @ApiModelProperty(value = "消息内容", required = true, example = "你好，在吗？")
    private String content;

    @ApiModelProperty(value = "消息类型（0-文本，1-图片，2-文件）", example = "0")
    private Integer messageType = 0;
    
    @ApiModelProperty(value = "文件名称（文件消息时使用）", example = "document.pdf")
    private String fileName;
    
    @ApiModelProperty(value = "文件大小（文件消息时使用）", example = "1024000")
    private Long fileSize;
}