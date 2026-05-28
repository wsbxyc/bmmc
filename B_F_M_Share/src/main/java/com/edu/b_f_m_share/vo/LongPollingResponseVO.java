package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 长轮询响应视图对象
 */
@Data
@ApiModel(value = "长轮询响应")
public class LongPollingResponseVO {

    @ApiModelProperty(value = "是否有新消息")
    private Boolean hasNew;

    @ApiModelProperty(value = "新消息列表")
    private List<ChatMessageVO> messages;

    @ApiModelProperty(value = "最后一条消息ID")
    private Long lastMsgId;

    @ApiModelProperty(value = "连接类型（long-polling/polling）")
    private String connectionType;

    @ApiModelProperty(value = "建议下次轮询间隔（毫秒）")
    private Integer nextPollInterval;
}