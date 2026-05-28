package com.edu.b_f_m_share.mapper;

import com.edu.b_f_m_share.entity.Report;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 举报Mapper接口
 */
@Mapper
public interface ReportMapper {

    /**
     * 插入举报记录
     */
    int insert(Report report);

    /**
     * 根据ID查询举报
     */
    Report selectById(@Param("id") Long id);

    /**
     * 更新举报信息
     */
    int updateById(Report report);

    /**
     * 根据用户和目标查询举报
     */
    Report findByUserAndTarget(@Param("userId") Long userId,
                               @Param("targetId") Long targetId,
                               @Param("targetType") Integer targetType);

    /**
     * 根据条件统计总数
     */
    Long countByCondition(@Param("auditStatus") Integer auditStatus,
                          @Param("targetType") Integer targetType);

    /**
     * 根据条件分页查询
     */
    List<Report> selectByCondition(@Param("auditStatus") Integer auditStatus,
                                   @Param("targetType") Integer targetType,
                                   @Param("offset") int offset,
                                   @Param("limit") int limit);
    // 在 ReportMapper.java 中添加
    int batchUpdateAuditStatus(@Param("reportIds") List<Long> reportIds,
                               @Param("auditStatus") Integer auditStatus,
                               @Param("adminId") Long adminId,
                               @Param("auditTime") LocalDateTime auditTime);
}