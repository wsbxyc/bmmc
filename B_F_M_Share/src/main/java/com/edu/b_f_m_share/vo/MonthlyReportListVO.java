package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 月度报告列表VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("月度报告列表信息")
public class MonthlyReportListVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("报告ID")
    private Long id;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("报告标题")
    private String title;

    @ApiModelProperty("年份")
    private Integer year;

    @ApiModelProperty("月份")
    private Integer month;

    @ApiModelProperty("总作品数")
    private Integer totalWorks;

    @ApiModelProperty("总评价数")
    private Integer totalReviews;

    @ApiModelProperty("生成时间")
    private LocalDateTime generateTime;
}