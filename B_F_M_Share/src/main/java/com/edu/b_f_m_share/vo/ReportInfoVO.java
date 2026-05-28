package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 举报信息VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "举报信息", description = "举报详情返回数据")
public class ReportInfoVO {

    @ApiModelProperty(value = "举报ID", example = "1")
    private Long reportId;

    @ApiModelProperty(value = "举报用户ID", example = "1001")
    private Long reportUserId;

    @ApiModelProperty(value = "举报用户名称", example = "张三")
    private String reportUserName;

    @ApiModelProperty(value = "被举报内容ID", example = "2001")
    private Long reportedContentId;

    @ApiModelProperty(value = "被举报内容类型：1-动态，2-评论，3-用户", example = "1")
    private Integer contentType;

    @ApiModelProperty(value = "被举报内容类型名称", example = "动态")
    private String contentTypeName;

    @ApiModelProperty(value = "被举报内容（冗余存储）", example = "这是一条违规内容")
    private String content;

    @ApiModelProperty(value = "被举报用户ID", example = "1002")
    private Long reportedUserId;

    @ApiModelProperty(value = "被举报用户名称", example = "李四")
    private String reportedUserName;

    @ApiModelProperty(value = "举报理由", example = "包含不良信息")
    private String reportContent;

    @ApiModelProperty(value = "举报时间", example = "2024-01-01 12:00:00")
    private LocalDateTime reportTime;

    @ApiModelProperty(value = "审核状态：0-待审核，1-违规，2-合规", example = "0")
    private Integer auditStatus;

    @ApiModelProperty(value = "审核状态名称", example = "待审核")
    private String auditStatusName;

    @ApiModelProperty(value = "审核时间", example = "2024-01-02 10:00:00")
    private LocalDateTime auditTime;

    @ApiModelProperty(value = "审核管理员ID", example = "5001")
    private Long adminId;

    @ApiModelProperty(value = "审核管理员名称", example = "王五")
    private String adminName;
}