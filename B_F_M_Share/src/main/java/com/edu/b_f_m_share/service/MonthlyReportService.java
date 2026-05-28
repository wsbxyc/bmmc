package com.edu.b_f_m_share.service;

import com.edu.b_f_m_share.dto.MonthlyReportGenerateDTO;
import com.edu.b_f_m_share.dto.MonthlyReportQueryDTO;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.vo.MonthlyReportListVO;
import com.edu.b_f_m_share.vo.MonthlyReportVO;

import java.util.List;
import java.util.Map;

/**
 * 月度报告服务接口
 */
public interface MonthlyReportService {

    /**
     * 生成月度报告
     */
    MonthlyReportVO generateReport(Long userId, MonthlyReportGenerateDTO generateDTO);

    /**
     * 获取月度报告详情
     */
    MonthlyReportVO getReport(Long userId, Long reportId);

    /**
     * 获取月度报告列表
     */
    List<MonthlyReportListVO> getReportList(Long userId, MonthlyReportQueryDTO queryDTO);

    /**
     * 获取月度报告总数
     */
    Long getReportTotal(Long userId, MonthlyReportQueryDTO queryDTO);

    /**
     * 删除月度报告
     */
    void deleteReport(Long userId, Long reportId);

    /**
     * 获取最新月度报告
     */
    MonthlyReportVO getLatestReport(Long userId);

    /**
     * 获取报告统计数据（用于图表）
     */
    Map<String, Object> getReportStats(Long userId, Integer year);

    /**
     * 检查报告是否存在
     */
    Boolean checkReportExists(Long userId, Integer year, Integer month);

    // ========== 管理员接口 ==========

    /**
     * 分页查询报告列表（管理员）
     */
    Map<String, Object> getReportListAdmin(PageQueryDTO pageQueryDTO);

    /**
     * 管理员删除报告
     */
    void deleteReportAdmin(Long id);
}