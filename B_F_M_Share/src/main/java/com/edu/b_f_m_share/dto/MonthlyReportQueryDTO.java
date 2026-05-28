package com.edu.b_f_m_share.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 月度报告查询DTO
 */
@Data
@ApiModel("月度报告查询参数")
public class MonthlyReportQueryDTO {

    @ApiModelProperty(value = "年份", example = "2024")
    private Integer year;

    @ApiModelProperty(value = "月份", example = "12")
    private Integer month;

    @ApiModelProperty(value = "页码", example = "1")
    private Integer pageNum = 1;

    @ApiModelProperty(value = "每页条数", example = "10")
    private Integer pageSize = 10;

    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}