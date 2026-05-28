package com.edu.b_f_m_share.service.impl;

import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.dto.ReportDTO;
import com.edu.b_f_m_share.entity.Report;
import com.edu.b_f_m_share.exception.BusinessException;
import com.edu.b_f_m_share.mapper.ReportMapper;
import com.edu.b_f_m_share.service.ReportService;
import com.edu.b_f_m_share.entity.Comment;
import com.edu.b_f_m_share.entity.Moment;
import com.edu.b_f_m_share.entity.User;
import com.edu.b_f_m_share.mapper.CommentMapper;
import com.edu.b_f_m_share.mapper.MomentMapper;
import com.edu.b_f_m_share.mapper.UserMapper;
import com.edu.b_f_m_share.vo.PageResult;
import com.edu.b_f_m_share.vo.ReportInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 举报服务实现类
 */
@Slf4j
@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private ReportMapper reportMapper;

    @Autowired
    private MomentMapper momentMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createReport(Long userId, ReportDTO reportDTO) {
        log.info("用户举报 - userId: {}, targetId: {}, targetType: {}",
                userId, reportDTO.getTargetId(), reportDTO.getTargetType());

        // 参数校验
        if (userId == null || userId <= 0) {
            throw BusinessException.paramError("举报用户ID不能为空");
        }

        // 校验目标类型
        if (reportDTO.getTargetType() == null ||
                reportDTO.getTargetType() < 1 ||
                reportDTO.getTargetType() > 3) {
            throw BusinessException.paramError("无效的举报目标类型");
        }

        // 校验目标ID
        if (reportDTO.getTargetId() == null || reportDTO.getTargetId() <= 0) {
            throw BusinessException.paramError("举报目标ID不能为空");
        }

        // 校验举报内容
        if (reportDTO.getReportContent() == null ||
                reportDTO.getReportContent().trim().isEmpty()) {
            throw BusinessException.paramError("举报理由不能为空");
        }

        // 检查是否重复举报（同一用户对同一目标只能举报一次）
        Report existingReport = reportMapper.findByUserAndTarget(
                userId, reportDTO.getTargetId(), reportDTO.getTargetType());
        if (existingReport != null) {
            throw BusinessException.duplicateResource("您已举报过该内容，请勿重复举报");
        }

        // 填充被举报内容
        String targetContent = reportDTO.getTargetContent();
        if (targetContent == null || targetContent.trim().isEmpty()) {
            if (reportDTO.getTargetType() == 1) { // 动态
                Moment moment = momentMapper.getById(reportDTO.getTargetId());
                if (moment != null) {
                    targetContent = moment.getContent();
                }
            } else if (reportDTO.getTargetType() == 2) { // 评论
                Comment comment = commentMapper.getById(reportDTO.getTargetId());
                if (comment != null) {
                    targetContent = comment.getContent();
                }
            } else if (reportDTO.getTargetType() == 3) { // 用户
                User user = userMapper.getById(reportDTO.getTargetId());
                if (user != null) {
                    targetContent = "用户：" + user.getUsername();
                }
            }
        }
        // 截取过长内容
        if (targetContent != null && targetContent.length() > 1000) {
            targetContent = targetContent.substring(0, 1000);
        }

        Report report = new Report();
        report.setId(System.currentTimeMillis()); // 使用时间戳生成ID，或使用雪花算法
        report.setReportUserId(userId);
        report.setTargetId(reportDTO.getTargetId());
        report.setTargetType(reportDTO.getTargetType());
        report.setTargetContent(targetContent);
        report.setReportContent(reportDTO.getReportContent());
        report.setReportTime(LocalDateTime.now());
        report.setAuditStatus(0); // 0=待审核
        report.setIsDeleted(0);

        int result = reportMapper.insert(report);
        if (result <= 0) {
            throw BusinessException.operateFailed("举报提交失败，请稍后重试");
        }

        log.info("举报创建成功 - reportId: {}", report.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditReport(Long reportId, Long adminId, Integer auditStatus) {
        log.info("审核举报 - reportId: {}, adminId: {}, auditStatus: {}",
                reportId, adminId, auditStatus);

        // 参数校验
        if (reportId == null || reportId <= 0) {
            throw BusinessException.paramError("举报ID不能为空");
        }

        if (adminId == null || adminId <= 0) {
            throw BusinessException.paramError("管理员ID不能为空");
        }

        // 校验审核状态
        if (auditStatus == null || (auditStatus != 1 && auditStatus != 2)) {
            throw BusinessException.paramError("无效的审核状态");
        }

        // 查询举报信息
        Report report = reportMapper.selectById(reportId);
        if (report == null) {
            throw BusinessException.resourceNotFound("举报信息不存在");
        }

        // 校验是否已审核
        if (report.getAuditStatus() != 0) {
            throw BusinessException.operateFailed("该举报已审核，请勿重复操作");
        }

        // 更新审核信息
        report.setAuditStatus(auditStatus);
        report.setAuditAdminId(adminId);
        report.setAuditTime(LocalDateTime.now());

        int result = reportMapper.updateById(report);
        if (result <= 0) {
            throw BusinessException.operateFailed("审核提交失败");
        }

        log.info("举报审核完成 - reportId: {}", reportId);
    }

    @Override
    public PageResult<ReportInfoVO> getReportList(PageQueryDTO pageQueryDTO,
                                                  Integer auditStatus,
                                                  Integer targetType) {
        // 参数校验
        if (pageQueryDTO == null) {
            throw BusinessException.paramError("分页参数不能为空");
        }

        // 校验分页参数
        if (pageQueryDTO.getPageNum() == null || pageQueryDTO.getPageNum() < 1) {
            pageQueryDTO.setPageNum(1);
        }
        if (pageQueryDTO.getPageSize() == null || pageQueryDTO.getPageSize() < 1) {
            pageQueryDTO.setPageSize(10);
        }

        // 使用PageQueryDTO提供的getOffset方法获取偏移量
        int offset = pageQueryDTO.getOffset();
        int limit = pageQueryDTO.getPageSize();

        // 查询总数
        Long total = reportMapper.countByCondition(auditStatus, targetType);

        // 如果没有数据，直接返回空结果
        if (total == null || total == 0) {
            // Java 8 兼容写法：使用 Collections.emptyList() 或 new ArrayList<>()
            return PageResult.<ReportInfoVO>builder()
                    .total(0L)
                    .records(Collections.emptyList())  // 修改点：List.of() -> Collections.emptyList()
                    .pageNum(pageQueryDTO.getPageNum())
                    .pageSize(pageQueryDTO.getPageSize())
                    .build();
        }

        // 查询列表
        List<Report> reportList = reportMapper.selectByCondition(
                auditStatus, targetType, offset, limit);

        // 转换为VO
        List<ReportInfoVO> voList = reportList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.<ReportInfoVO>builder()
                .total(total)
                .records(voList)
                .pageNum(pageQueryDTO.getPageNum())
                .pageSize(pageQueryDTO.getPageSize())
                .build();
    }

    @Override
    public ReportInfoVO getReportDetail(Long reportId) {
        if (reportId == null || reportId <= 0) {
            throw BusinessException.paramError("举报ID不能为空");
        }

        Report report = reportMapper.selectById(reportId);
        if (report == null) {
            throw BusinessException.resourceNotFound("举报信息不存在");
        }
        return convertToVO(report);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAuditReport(List<Long> reportIds, Long adminId, Integer auditStatus) {
        log.info("批量审核举报 - reportIds: {}, adminId: {}, auditStatus: {}",
                reportIds, adminId, auditStatus);

        // 参数校验
        if (CollectionUtils.isEmpty(reportIds)) {
            throw BusinessException.paramError("请选择要审核的举报");
        }

        if (adminId == null || adminId <= 0) {
            throw BusinessException.paramError("管理员ID不能为空");
        }

        // 校验审核状态
        if (auditStatus == null || (auditStatus != 1 && auditStatus != 2)) {
            throw BusinessException.paramError("无效的审核状态");
        }

        // 批量更新 - 使用Mapper的批量更新方法提高性能
        LocalDateTime now = LocalDateTime.now();
        int updatedCount = reportMapper.batchUpdateAuditStatus(reportIds, auditStatus, adminId, now);

        log.info("批量审核完成 - 成功: {}, 总提交: {}", updatedCount, reportIds.size());

        if (updatedCount == 0) {
            throw BusinessException.operateFailed("批量审核失败，没有符合条件的举报记录");
        }
    }

    /**
     * 将实体转换为VO
     */
    private ReportInfoVO convertToVO(Report report) {
        if (report == null) {
            return null;
        }

        ReportInfoVO vo = new ReportInfoVO();
        BeanUtils.copyProperties(report, vo);

        // 设置字段映射
        vo.setReportId(report.getId());
        vo.setReportUserId(report.getReportUserId());
        vo.setReportContent(report.getReportContent());
        vo.setReportedContentId(report.getTargetId());
        vo.setContentType(report.getTargetType());
        vo.setContent(report.getTargetContent());
        vo.setAdminId(report.getAuditAdminId());

        // 设置类型名称
        vo.setContentTypeName(getTargetTypeName(report.getTargetType()));
        vo.setAuditStatusName(getAuditStatusName(report.getAuditStatus()));

        return vo;
    }

    /**
     * 获取目标类型名称
     */
    private String getTargetTypeName(Integer targetType) {
        if (targetType == null) return "未知";
        switch (targetType) {
            case 1: return "动态";
            case 2: return "评论";
            case 3: return "用户";
            default: return "未知";
        }
    }

    /**
     * 获取审核状态名称
     */
    private String getAuditStatusName(Integer auditStatus) {
        if (auditStatus == null) return "未知";
        switch (auditStatus) {
            case 0: return "待审核";
            case 1: return "违规";
            case 2: return "合规";
            default: return "未知";
        }
    }
}