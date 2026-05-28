package com.edu.b_f_m_share.service;

import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.dto.ReportDTO;
import com.edu.b_f_m_share.vo.PageResult;
import com.edu.b_f_m_share.vo.ReportInfoVO;

import java.util.List;

/**
 * 举报服务接口
 */
public interface ReportService {

    /**
     * 创建举报
     * @param userId 举报人ID
     * @param reportDTO 举报参数
     */
    void createReport(Long userId, ReportDTO reportDTO);

    /**
     * 审核举报
     * @param reportId 举报ID
     * @param adminId 管理员ID
     * @param auditStatus 审核状态 (1=违规，2=合规)
     */
    void auditReport(Long reportId, Long adminId, Integer auditStatus);

    /**
     * 分页查询举报列表
     * @param pageQueryDTO 分页查询参数
     * @param auditStatus 审核状态（可选）
     * @param targetType 目标类型（可选）
     * @return 分页结果
     */
    PageResult<ReportInfoVO> getReportList(PageQueryDTO pageQueryDTO,
                                           Integer auditStatus,
                                           Integer targetType);

    /**
     * 获取举报详情
     * @param reportId 举报ID
     * @return 举报详情
     */
    ReportInfoVO getReportDetail(Long reportId);

    /**
     * 批量审核举报
     * @param reportIds 举报ID列表
     * @param adminId 管理员ID
     * @param auditStatus 审核状态
     */
    void batchAuditReport(List<Long> reportIds, Long adminId, Integer auditStatus);
}