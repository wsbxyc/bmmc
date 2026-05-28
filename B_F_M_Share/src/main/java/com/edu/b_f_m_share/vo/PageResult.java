package com.edu.b_f_m_share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 通用分页结果封装类
 * @param <T> 数据类型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "分页查询结果", description = "统一的分页返回格式")
public class PageResult<T> {

    /**
     * 总记录数
     */
    @ApiModelProperty(value = "总记录数", example = "100")
    private Long total;

    /**
     * 当前页数据列表
     */
    @ApiModelProperty(value = "当前页数据列表")
    private List<T> records;

    /**
     * 当前页码
     */
    @ApiModelProperty(value = "当前页码", example = "1")
    private Integer pageNum;

    /**
     * 每页大小
     */
    @ApiModelProperty(value = "每页大小", example = "10")
    private Integer pageSize;

    /**
     * 总页数
     */
    @ApiModelProperty(value = "总页数", example = "10")
    public Integer getPages() {
        if (total == null || pageSize == null || pageSize == 0) {
            return 0;
        }
        return (int) Math.ceil((double) total / pageSize);
    }

    /**
     * 是否有上一页
     */
    @ApiModelProperty(value = "是否有上一页", example = "false")
    public Boolean getHasPrevious() {
        return pageNum != null && pageNum > 1;
    }

    /**
     * 是否有下一页
     */
    @ApiModelProperty(value = "是否有下一页", example = "true")
    public Boolean getHasNext() {
        if (pageNum == null || pageSize == null || total == null) {
            return false;
        }
        return pageNum < getPages();
    }

    /**
     * 当前页记录数
     */
    @ApiModelProperty(value = "当前页记录数", example = "10")
    public Integer getCurrentSize() {
        return records != null ? records.size() : 0;
    }

    /**
     * 是否为空
     */
    @ApiModelProperty(value = "是否为空", example = "false")
    public Boolean getIsEmpty() {
        return records == null || records.isEmpty();
    }
}