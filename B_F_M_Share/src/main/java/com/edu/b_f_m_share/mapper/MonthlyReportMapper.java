package com.edu.b_f_m_share.mapper;

import com.edu.b_f_m_share.dto.MonthlyReportQueryDTO;
import com.edu.b_f_m_share.entity.MonthlyReport;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 月度报告Mapper接口
 */
@Mapper
public interface MonthlyReportMapper {

    // ========== 基础CRUD ==========

    /**
     * 根据ID查询报告
     */
    MonthlyReport getById(@Param("id") Long id);

    /**
     * 根据ID查询报告（忽略删除状态）
     */
    MonthlyReport getByIdIgnoreStatus(@Param("id") Long id);

    /**
     * 插入报告
     */
    void insert(MonthlyReport report);

    /**
     * 逻辑删除报告
     */
    void delete(@Param("id") Long id);

    /**
     * 获取报告列表
     */
    List<MonthlyReport> getReportList(@Param("userId") Long userId,
                                      @Param("query") MonthlyReportQueryDTO query);

    /**
     * 获取报告总数
     */
    Long getReportTotal(@Param("userId") Long userId,
                        @Param("query") MonthlyReportQueryDTO query);

    /**
     * 根据年月获取报告
     */
    MonthlyReport getReportByYearMonth(@Param("userId") Long userId,
                                       @Param("year") Integer year,
                                       @Param("month") Integer month);

    /**
     * 获取最新报告
     */
    MonthlyReport getLatestReport(@Param("userId") Long userId);


    // ========== 统计数据 - 修正所有使用 @MapKey 的方法返回类型 ==========

    /**
     * 获取图书月度统计
     * 注意：使用聚合函数，返回单行数据，使用stat_type作为key
     */
    @MapKey("stat_type")
    Map<String, Map<String, Object>> getBookStatsByMonth(@Param("params") Map<String, Object> params);

    /**
     * 获取电影月度统计
     * 注意：使用聚合函数，返回单行数据，使用stat_type作为key
     */
    @MapKey("stat_type")
    Map<String, Map<String, Object>> getFilmStatsByMonth(@Param("params") Map<String, Object> params);

    /**
     * 获取音乐月度统计
     * 注意：使用聚合函数，返回单行数据，使用stat_type作为key
     */
    @MapKey("stat_type")
    Map<String, Map<String, Object>> getMusicStatsByMonth(@Param("params") Map<String, Object> params);

    /**
     * 获取最爱项目 - 返回多行数据，使用type作为key
     */
    @MapKey("type")
    Map<String, Map<String, Object>> getFavoriteItems(@Param("params") Map<String, Object> params);

    /**
     * 获取活跃天数
     */
    Integer getActiveDays(@Param("params") Map<String, Object> params);

    /**
     * 获取每日分布 - day字段作为key
     */
    @MapKey("day")
    Map<Integer, Map<String, Object>> getDailyDistribution(@Param("params") Map<String, Object> params);

    /**
     * 获取月度分布 - month字段作为key
     */
    @MapKey("month")
    Map<Integer, Map<String, Object>> getMonthlyDistribution(@Param("userId") Long userId,
                                                             @Param("year") Integer year);

    /**
     * 获取总览统计 - 添加stat_type字段作为Map的key
     */
    @MapKey("stat_type")
    Map<String, Map<String, Object>> getOverviewStats(@Param("userId") Long userId,
                                                      @Param("year") Integer year);

    /**
     * 获取图书年度统计 - 添加stat_type字段作为Map的key
     */
    @MapKey("stat_type")
    Map<String, Map<String, Object>> getBookStats(@Param("userId") Long userId,
                                                  @Param("year") Integer year);

    /**
     * 获取电影年度统计 - 添加stat_type字段作为Map的key
     */
    @MapKey("stat_type")
    Map<String, Map<String, Object>> getFilmStats(@Param("userId") Long userId,
                                                  @Param("year") Integer year);

    /**
     * 获取音乐年度统计 - 添加stat_type字段作为Map的key
     */
    @MapKey("stat_type")
    Map<String, Map<String, Object>> getMusicStats(@Param("userId") Long userId,
                                                   @Param("year") Integer year);

    // ========== 调试用查询 ==========

    /**
     * 检查用户图书总数
     */
    Integer checkUserBookCount(@Param("userId") Long userId);

    /**
     * 检查用户电影总数
     */
    Integer checkUserFilmCount(@Param("userId") Long userId);

    /**
     * 检查用户音乐总数
     */
    Integer checkUserMusicCount(@Param("userId") Long userId);

    /**
     * 检查用户当月图书数量
     */
    Integer checkUserMonthBookCount(@Param("params") Map<String, Object> params);

    // ========== 管理员接口 ==========

    /**
     * 管理员分页查询所有报告
     */
    List<MonthlyReport> getReportListAdmin(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 管理员获取所有报告总数
     */
    Long getReportTotalAdmin();
}