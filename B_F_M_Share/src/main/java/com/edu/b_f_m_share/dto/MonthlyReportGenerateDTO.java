package com.edu.b_f_m_share.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 月度报告生成DTO
 */
@Data
@ApiModel("月度报告生成参数")
public class MonthlyReportGenerateDTO {

    @NotNull(message = "年份不能为空")
    @Min(value = 2020, message = "年份最小为2020")
    @Max(value = 2100, message = "年份最大为2100")
    @ApiModelProperty(value = "年份", required = true, example = "2024")
    private Integer year;

    @NotNull(message = "月份不能为空")
    @Min(value = 1, message = "月份范围为1-12")
    @Max(value = 12, message = "月份范围为1-12")
    @ApiModelProperty(value = "月份", required = true, example = "12")
    private Integer month;
}