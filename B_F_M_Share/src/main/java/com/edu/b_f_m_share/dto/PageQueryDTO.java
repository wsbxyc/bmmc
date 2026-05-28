package com.edu.b_f_m_share.dto;

import com.edu.b_f_m_share.constant.CommonConstants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "分页查询公共参数", description = "所有分页查询接口的通用参数")
public class PageQueryDTO {

    /**
     * 当前页码
     * 默认为1，最小值为1（防止传入0或负数页码）
     */
    @ApiModelProperty(value = "当前页码，默认1", example = "1")
    @Min(value = 1, message = "页码不能小于1")
    private Integer pageNum = CommonConstants.DEFAULT_PAGE_NUM;

    /**
     * 每页条数
     * 默认为10，最小值为1，最大值为100（防止单页数据量过大导致性能问题）
     */
    @ApiModelProperty(value = "每页条数，默认10，最大100", example = "10")
    @Min(value = 1, message = "每页条数不能小于1")
    private Integer pageSize = CommonConstants.DEFAULT_PAGE_SIZE;

    /**
     * 排序字段
     * 支持传入实体类字段名（如：createTime、score、publishTime）
     * 适配场景：图书/电影按评分排序、动态按发布时间排序、日志按操作时间排序等
     */
    @ApiModelProperty(value = "排序字段（如createTime/score/publishTime）", example = "publishTime")
    private String sortField;

    /**
     * 排序方式
     * 0：升序，1：降序（默认1）
     * 适配场景：图书按评分升序/降序、动态按发布时间倒序等
     */
    @ApiModelProperty(value = "排序方式：0-升序，1-降序，默认1", example = "1")
    private Integer sortType = CommonConstants.SORT_TYPE_DESC;

    /**
     * 计算分页起始位置（供MyBatis等持久层框架使用）
     * 公式：(pageNum - 1) * pageSize
     * @return 分页起始索引
     */
    public Integer getStartIndex() {
        return (this.pageNum - 1) * this.pageSize;
    }

    /**
     * 校验排序方式合法性
     * 自动修正非法的排序方式为降序(1)
     */
    public void checkSortType() {
        if (sortType == null || (sortType != CommonConstants.SORT_TYPE_ASC && sortType != CommonConstants.SORT_TYPE_DESC)) {
            this.sortType = CommonConstants.SORT_TYPE_DESC; // 默认降序
        }
    }

    /**
     * 获取SQL排序语句（方便MyBatis使用）
     * @return 排序语句，如 "create_time DESC"
     */
    public String getOrderByClause() {
        if (sortField == null || sortField.trim().isEmpty()) {
            return null;
        }
        String direction = (sortType == CommonConstants.SORT_TYPE_ASC) ? "ASC" : "DESC";

        // 驼峰转下划线（示例：createTime -> create_time）
        String column = sortField.replaceAll("([A-Z])", "_$1").toLowerCase();

        return column + " " + direction;
    }

    /**
     * 获取排序类型字符串（兼容旧代码）
     * @return "asc" 或 "desc"
     */
    public String getSortTypeAsString() {
        return (sortType == CommonConstants.SORT_TYPE_ASC) ? "asc" : "desc";
    }
    /**
     * 获取偏移量
     */
    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
