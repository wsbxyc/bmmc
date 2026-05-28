package com.edu.b_f_m_share.mapper;

import com.edu.b_f_m_share.entity.Moment;
import com.edu.b_f_m_share.entity.Report;
import com.edu.b_f_m_share.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 管理员Mapper接口
 */
@Mapper
public interface AdminMapper {

    // ============ 统计相关 ============
    long countUsers();
    long countMoments();
    long countReports();
    long countBooks();
    long countFilms();
    long countMusics();

    // ============ 用户管理 ============
    /**
     * 分页查询用户
     * @param keyword 用户名关键词（可选）
     * @param offset 偏移量
     * @param limit 条数
     */
    List<User> selectUserList(@Param("keyword") String keyword, @Param("offset") int offset, @Param("limit") int limit);

    long countUserList(@Param("keyword") String keyword);

    /**
     * 更新用户状态
     */
    void updateUserStatus(User user);

    // ============ 动态管理 ============
    /**
     * 分页查询动态
     */
    List<Moment> selectMomentList(@Param("keyword") String keyword, @Param("offset") int offset, @Param("limit") int limit);

    long countMomentList(@Param("keyword") String keyword);

    /**
     * 逻辑删除动态
     */
    void deleteMoment(@Param("id") Long id);

    /**
     * 逻辑删除评论 (状态置为0)
     */
    void deleteComment(@Param("id") Long id);
    
    /**
     * 逻辑删除评论的直接回复 (状态置为0)
     */
    void deleteCommentReplies(@Param("id") Long id);

    // ============ 举报管理 ============
    /**
     * 分页查询举报
     */
    List<Report> selectReportList(@Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);

    long countReportList(@Param("status") Integer status);

    /**
     * 更新举报状态
     */
    void updateReportStatus(@Param("id") Long id, @Param("status") Integer status, @Param("adminId") Long adminId);

    /**
     * 根据ID查询举报
     */
    Report getReportById(Long id);

    // ============ 审核管理 ============
    // 待审核动态
    List<Moment> selectPendingMoments(@Param("offset") int offset, @Param("limit") int limit);
    long countPendingMoments();

    // 待审核评论
    // 注意：这里需要引入Comment实体类，如果未引入需要导包
    List<com.edu.b_f_m_share.entity.Comment> selectPendingComments(@Param("offset") int offset, @Param("limit") int limit);
    long countPendingComments();

    // 更新审核状态
    void updateMomentAuditStatus(@Param("id") Long id, @Param("status") Integer status);
    void updateCommentAuditStatus(@Param("id") Long id, @Param("status") Integer status);

    // 批量更新审核状态
    void batchUpdateMomentAuditStatus(@Param("ids") List<Long> ids, @Param("status") Integer status);
    void batchUpdateCommentAuditStatus(@Param("ids") List<Long> ids, @Param("status") Integer status);
}
