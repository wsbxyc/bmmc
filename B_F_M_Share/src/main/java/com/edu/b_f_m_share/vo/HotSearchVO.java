package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 热门搜索VO
 */
@Data
@ApiModel(value = "热门搜索VO", description = "热门搜索词展示对象")
public class HotSearchVO {

    @ApiModelProperty(value = "搜索关键词", example = "周杰伦")
    private String keyword;

    @ApiModelProperty(value = "搜索次数", example = "1024")
    private Integer searchCount;

    @ApiModelProperty(value = "排名", example = "1")
    private Integer rank;
}