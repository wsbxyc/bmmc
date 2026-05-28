package com.edu.b_f_m_share.service;

import com.edu.b_f_m_share.dto.AdminLoginDTO;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.entity.Moment;
import com.edu.b_f_m_share.entity.Report;
import com.edu.b_f_m_share.entity.User;
import com.edu.b_f_m_share.vo.AdminVO;

import java.util.List;
import java.util.Map;

/**
 * 管理员服务接口
 */
public interface AdminService {

    /**
     * 管理员登录
     */
    AdminVO login(AdminLoginDTO loginDTO);

    /**
     * 退出登录
     */
    void logout(String token);

    /**
     * 获取首页统计数据
     */
    Map<String, Object> getHomeStats();

    /**
     * 用户管理 - 列表
     */
    Map<String, Object> getUserList(PageQueryDTO pageQueryDTO, String keyword);

    /**
     * 用户管理 - 禁用/解禁
     */
    void banUser(Long userId, Integer type); // type: 1=禁用, 0=解禁

    /**
     * 动态管理 - 列表
     */
    Map<String, Object> getMomentList(PageQueryDTO pageQueryDTO, String keyword);

    /**
     * 动态管理 - 删除
     */
    void deleteMoment(Long momentId);

    /**
     * 举报管理 - 列表
     */
    Map<String, Object> getReportList(PageQueryDTO pageQueryDTO, Integer status);

    /**
     * 举报管理 - 审核
     */
    void auditReport(Long reportId, Integer status, Long adminId);

    /**
     * 审核管理 - 获取待审核列表
     * @param type 0=动态, 1=评论
     */
    Map<String, Object> getAuditList(PageQueryDTO pageQueryDTO, Integer type);

    /**
     * 审核管理 - 单条审核
     * @param id 目标ID
     * @param type 0=动态, 1=评论
     * @param status 1=通过, 2=驳回
     */
    void auditContent(Long id, Integer type, Integer status);

    /**
     * 审核管理 - 批量审核
     */
    void auditContentBatch(Map<String, Object> params);
}
