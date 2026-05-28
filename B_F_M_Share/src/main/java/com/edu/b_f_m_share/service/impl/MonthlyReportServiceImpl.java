package com.edu.b_f_m_share.service.impl;

import com.alibaba.fastjson.JSON;
import com.edu.b_f_m_share.constant.ReportConstants;
import com.edu.b_f_m_share.dto.MonthlyReportGenerateDTO;
import com.edu.b_f_m_share.dto.MonthlyReportQueryDTO;
import com.edu.b_f_m_share.entity.MonthlyReport;
import com.edu.b_f_m_share.exception.BusinessException;
import com.edu.b_f_m_share.mapper.MonthlyReportMapper;
import com.edu.b_f_m_share.service.MonthlyReportService;
import com.edu.b_f_m_share.vo.MonthlyReportListVO;
import com.edu.b_f_m_share.vo.MonthlyReportVO;
import com.edu.b_f_m_share.vo.MonthlyStatsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 月度报告服务实现类
 */
@Slf4j
@Service
public class MonthlyReportServiceImpl implements MonthlyReportService {

    @Autowired
    private MonthlyReportMapper reportMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MonthlyReportVO generateReport(Long userId, MonthlyReportGenerateDTO generateDTO) {
        log.info(ReportConstants.LOG_GENERATE_REPORT, userId, generateDTO.getYear(), generateDTO.getMonth());

        // 参数校验
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }

        // 检查是否已存在该月报告
        MonthlyReport existingReport = reportMapper.getReportByYearMonth(userId,
                generateDTO.getYear(), generateDTO.getMonth());
        if (existingReport != null) {
            throw BusinessException.duplicateResource("该月度报告已存在");
        }

        try {
            // 添加调试日志：检查用户数据
            checkUserData(userId, generateDTO);

            // 获取统计数据 - 使用 MonthlyStatsVO
            MonthlyStatsVO bookStats = generateBookStats(userId, generateDTO);
            MonthlyStatsVO filmStats = generateFilmStats(userId, generateDTO);
            MonthlyStatsVO musicStats = generateMusicStats(userId, generateDTO);
            MonthlyStatsVO overview = generateOverview(userId, generateDTO, bookStats, filmStats, musicStats);

            // 构建报告数据
            MonthlyReport report = new MonthlyReport();
            report.setUserId(userId);
            report.setYear(generateDTO.getYear());
            report.setMonth(generateDTO.getMonth());
            report.setTitle(String.format(ReportConstants.TITLE_TEMPLATE,
                    generateDTO.getYear(), generateDTO.getMonth()));
            report.setGenerateTime(LocalDateTime.now());
            report.setSummary(generateSummary(overview));

            // 转换为JSON存储 - 转换为 MonthlyReportVO 的内部类
            report.setBookStats(JSON.toJSONString(convertToBookStatsVO(bookStats)));
            report.setFilmStats(JSON.toJSONString(convertToFilmStatsVO(filmStats)));
            report.setMusicStats(JSON.toJSONString(convertToMusicStatsVO(musicStats)));
            report.setOverview(JSON.toJSONString(convertToOverviewVO(overview)));

            // 保存报告
            reportMapper.insert(report);

            // 清除缓存
            clearReportCache(userId);

            // 转换为VO返回
            MonthlyReportVO result = convertToVO(report);

            log.info("报告生成成功 - 用户ID: {}, 年份: {}, 月份: {}, 作品数: {}",
                    userId, generateDTO.getYear(), generateDTO.getMonth(), overview.getTotalWorks());

            return result;

        } catch (Exception e) {
            log.error("生成月度报告失败，userId：{}，year：{}，month：{}",
                    userId, generateDTO.getYear(), generateDTO.getMonth(), e);
            throw BusinessException.operateFailed("生成月度报告失败: " + e.getMessage());
        }
    }

    @Override
    public MonthlyReportVO getReport(Long userId, Long reportId) {
        log.info(ReportConstants.LOG_GET_REPORT, userId, reportId);

        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        if (reportId == null) {
            throw BusinessException.paramError("报告ID不能为空");
        }

        // 尝试从缓存获取
        String cacheKey = ReportConstants.CACHE_KEY_PREFIX + reportId;
        Object cachedObj = redisTemplate.opsForValue().get(cacheKey);
        
        if (cachedObj != null) {
            try {
                // 如果缓存中存储的是 LinkedHashMap（这是 Jackson 默认反序列化 Object 的行为），需要手动转换
                if (cachedObj instanceof Map) {
                    String jsonStr = JSON.toJSONString(cachedObj);
                    MonthlyReportVO reportVO = JSON.parseObject(jsonStr, MonthlyReportVO.class);
                    log.info("从缓存获取月度报告（Map转换），缓存key：{}", cacheKey);
                    return reportVO;
                } else if (cachedObj instanceof MonthlyReportVO) {
                    log.info("从缓存获取月度报告，缓存key：{}", cacheKey);
                    return (MonthlyReportVO) cachedObj;
                }
            } catch (Exception e) {
                log.warn("缓存反序列化失败，删除缓存 key: {}", cacheKey, e);
                redisTemplate.delete(cacheKey);
            }
        }

        // 查询数据库
        MonthlyReport report = reportMapper.getById(reportId);
        if (report == null) {
            // 再次检查是否是已删除的报告
            report = reportMapper.getByIdIgnoreStatus(reportId);
            if (report != null && report.getIsDeleted() == 1) {
                // 如果是已删除的，我们假装成功，清理缓存即可
                clearReportCache(userId);
                redisTemplate.delete(ReportConstants.CACHE_KEY_PREFIX + reportId);
                return null;
            }
            throw BusinessException.resourceNotFound("报告不存在");
        }

        // 权限校验
        if (!report.getUserId().equals(userId)) {
            throw BusinessException.noPermission("无权查看该报告");
        }

        MonthlyReportVO reportVO = convertToVO(report);

        // 存入缓存
        redisTemplate.opsForValue().set(cacheKey, reportVO,
                ReportConstants.CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);

        return reportVO;
    }

    @Override
    public List<MonthlyReportListVO> getReportList(Long userId, MonthlyReportQueryDTO queryDTO) {
        log.info(ReportConstants.LOG_GET_REPORT_LIST, userId, queryDTO.getYear(), queryDTO.getMonth());

        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }

        // 尝试从缓存获取列表
        String cacheKey = ReportConstants.CACHE_KEY_LIST + userId + ":"
                + queryDTO.getYear() + ":" + queryDTO.getMonth() + ":"
                + queryDTO.getPageNum() + ":" + queryDTO.getPageSize();

        @SuppressWarnings("unchecked")
        List<MonthlyReportListVO> cachedList = (List<MonthlyReportListVO>) redisTemplate.opsForValue().get(cacheKey);
        if (cachedList != null) {
            log.info("从缓存获取报告列表，缓存key：{}", cacheKey);
            return cachedList;
        }

        // 查询数据库
        List<MonthlyReport> reports = reportMapper.getReportList(userId, queryDTO);

        List<MonthlyReportListVO> list = reports.stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());

        // 存入缓存
        redisTemplate.opsForValue().set(cacheKey, list, 30, TimeUnit.MINUTES);

        return list;
    }

    @Override
    public Long getReportTotal(Long userId, MonthlyReportQueryDTO queryDTO) {
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        return reportMapper.getReportTotal(userId, queryDTO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReport(Long userId, Long reportId) {
        log.info(ReportConstants.LOG_DELETE_REPORT, userId, reportId);

        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        if (reportId == null) {
            throw BusinessException.paramError("报告ID不能为空");
        }

        MonthlyReport report = reportMapper.getById(reportId);
        if (report == null) {
            throw BusinessException.resourceNotFound("报告不存在");
        }

        if (!report.getUserId().equals(userId)) {
            throw BusinessException.noPermission("无权删除该报告");
        }

        // 物理删除
        reportMapper.delete(reportId);
        // 清除缓存
        clearReportCache(userId);
        redisTemplate.delete(ReportConstants.CACHE_KEY_PREFIX + reportId);
        log.info("用户物理删除月度报告成功，reportId：{}，userId：{}", reportId, userId);
    }

    @Override
    public MonthlyReportVO getLatestReport(Long userId) {
        log.info(ReportConstants.LOG_GET_LATEST_REPORT, userId);

        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }

        // 尝试从缓存获取
        String cacheKey = ReportConstants.CACHE_KEY_LATEST + userId;
        MonthlyReportVO cachedVO = (MonthlyReportVO) redisTemplate.opsForValue().get(cacheKey);
        if (cachedVO != null) {
            log.info("从缓存获取最新报告，缓存key：{}", cacheKey);
            return cachedVO;
        }

        // 查询数据库
        MonthlyReport report = reportMapper.getLatestReport(userId);
        if (report == null) {
            return null;
        }

        MonthlyReportVO reportVO = convertToVO(report);

        // 存入缓存
        redisTemplate.opsForValue().set(cacheKey, reportVO, 1, TimeUnit.HOURS);

        return reportVO;
    }

    @Override
    public Map<String, Object> getReportStats(Long userId, Integer year) {
        log.info(ReportConstants.LOG_GET_REPORT_STATS, userId, year);

        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }

        Map<String, Object> stats = new HashMap<>();

        // 获取月度报告数量分布 - 返回的是 Map<Integer, Map<String, Object>>
        Map<Integer, Map<String, Object>> monthlyDistributionMap = reportMapper.getMonthlyDistribution(userId, year);
        // 转换为 List 格式以便前端使用
        List<Map<String, Object>> monthlyDistribution = new ArrayList<>();
        if (monthlyDistributionMap != null) {
            for (Map.Entry<Integer, Map<String, Object>> entry : monthlyDistributionMap.entrySet()) {
                Map<String, Object> item = new HashMap<>(entry.getValue());
                item.put("month", entry.getKey());
                monthlyDistribution.add(item);
            }
        }
        stats.put("monthlyDistribution", monthlyDistribution);

        // 获取总览统计 - 返回的是 Map<String, Map<String, Object>>
        Map<String, Map<String, Object>> overviewMap = reportMapper.getOverviewStats(userId, year);
        Map<String, Object> overview = new HashMap<>();
        if (overviewMap != null && !overviewMap.isEmpty()) {
            // 获取第一个条目（因为使用了stat_type作为key）
            overview = overviewMap.values().iterator().next();
        }
        stats.put("overview", overview);

        // 获取各类型统计
        Map<String, Object> typeStats = new HashMap<>();

        Map<String, Map<String, Object>> bookStatsMap = reportMapper.getBookStats(userId, year);
        typeStats.put("book", bookStatsMap != null && !bookStatsMap.isEmpty() ?
                bookStatsMap.values().iterator().next() : new HashMap<>());

        Map<String, Map<String, Object>> filmStatsMap = reportMapper.getFilmStats(userId, year);
        typeStats.put("film", filmStatsMap != null && !filmStatsMap.isEmpty() ?
                filmStatsMap.values().iterator().next() : new HashMap<>());

        Map<String, Map<String, Object>> musicStatsMap = reportMapper.getMusicStats(userId, year);
        typeStats.put("music", musicStatsMap != null && !musicStatsMap.isEmpty() ?
                musicStatsMap.values().iterator().next() : new HashMap<>());

        stats.put("typeStats", typeStats);

        return stats;
    }

    @Override
    public Boolean checkReportExists(Long userId, Integer year, Integer month) {
        return reportMapper.getReportByYearMonth(userId, year, month) != null;
    }

    // ========== 管理员接口 ==========

    @Override
    public Map<String, Object> getReportListAdmin(com.edu.b_f_m_share.dto.PageQueryDTO pageQueryDTO) {
        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();
        List<MonthlyReport> reportList = reportMapper.getReportListAdmin(offset, pageQueryDTO.getPageSize());
        Long total = reportMapper.getReportTotalAdmin();

        List<MonthlyReportListVO> voList = reportList.stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("list", voList);
        result.put("total", total);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReportAdmin(Long id) {
        // 先获取报告以获取userId清理缓存
        MonthlyReport report = reportMapper.getById(id);
        
        // 如果没找到，尝试获取已删除状态的报告（虽然改为物理删除后可能不需要了，但为了兼容性保留）
        if (report == null) {
            report = reportMapper.getByIdIgnoreStatus(id);
        }

        if (report != null) {
            // 执行物理删除
            reportMapper.delete(id);
            
            // 清理缓存
            clearReportCache(report.getUserId());
            redisTemplate.delete(ReportConstants.CACHE_KEY_PREFIX + id);
            log.info("管理员物理删除月度报告成功，reportId：{}，userId：{}", id, report.getUserId());
        } else {
            log.warn("管理员删除月度报告失败，报告不存在，reportId：{}", id);
        }
    }

    // ========== 私有方法 ==========

    /**
     * 检查用户数据（用于调试）
     */
    private void checkUserData(Long userId, MonthlyReportGenerateDTO generateDTO) {
        try {
            // 查询用户是否有任何记录
            Integer bookCount = reportMapper.checkUserBookCount(userId);
            Integer filmCount = reportMapper.checkUserFilmCount(userId);
            Integer musicCount = reportMapper.checkUserMusicCount(userId);

            log.info("用户 {} 总数据量 - 图书: {}, 电影: {}, 音乐: {}",
                    userId, bookCount, filmCount, musicCount);

            // 查询当月数据
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("startDate", getStartDate(generateDTO));
            params.put("endDate", getEndDate(generateDTO));

            Integer monthBookCount = reportMapper.checkUserMonthBookCount(params);
            log.info("用户 {} {}-{} 月数据量 - 图书: {}",
                    userId, generateDTO.getYear(), generateDTO.getMonth(), monthBookCount);
        } catch (Exception e) {
            log.warn("检查用户数据失败", e);
        }
    }

    /**
     * 获取开始日期
     */
    private LocalDate getStartDate(MonthlyReportGenerateDTO generateDTO) {
        return LocalDate.of(generateDTO.getYear(), generateDTO.getMonth(), 1);
    }

    /**
     * 获取结束日期
     */
    private LocalDate getEndDate(MonthlyReportGenerateDTO generateDTO) {
        if (generateDTO.getMonth() == 12) {
            return LocalDate.of(generateDTO.getYear(), 12, 31);
        } else {
            return LocalDate.of(generateDTO.getYear(), generateDTO.getMonth() + 1, 1).minusDays(1);
        }
    }

    /**
     * 生成图书统计数据 - 返回 MonthlyStatsVO
     */
    private MonthlyStatsVO generateBookStats(Long userId, MonthlyReportGenerateDTO generateDTO) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("startDate", getStartDate(generateDTO));
        params.put("endDate", getEndDate(generateDTO));

        log.info("图书统计时间范围: {} 至 {}", params.get("startDate"), params.get("endDate"));

        Map<String, Map<String, Object>> statsMap = reportMapper.getBookStatsByMonth(params);
        Map<String, Object> stats = new HashMap<>();
        if (statsMap != null && !statsMap.isEmpty()) {
            // 获取第一个条目（因为使用了stat_type作为key）
            stats = statsMap.values().iterator().next();
        }

        log.info("图书统计原始结果: {}", stats);

        return MonthlyStatsVO.builder()
                .bookReadCount(getIntValue(stats.get("readCount")))
                .bookReadingCount(getIntValue(stats.get("readingCount")))
                .bookWantCount(getIntValue(stats.get("wantCount")))
                .bookReviewCount(getIntValue(stats.get("reviewCount")))
                .bookAverageRating(getDoubleValue(stats.get("averageRating")))
                .favoriteBooks(getFavoriteItems(params, "book"))
                .favoriteAuthors(getFavoriteItems(params, "author"))
                .favoriteBookCategories(getFavoriteItems(params, "category"))
                .build();
    }

    /**
     * 生成电影统计数据 - 返回 MonthlyStatsVO
     */
    private MonthlyStatsVO generateFilmStats(Long userId, MonthlyReportGenerateDTO generateDTO) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("startDate", getStartDate(generateDTO));
        params.put("endDate", getEndDate(generateDTO));

        log.info("电影统计时间范围: {} 至 {}", params.get("startDate"), params.get("endDate"));

        Map<String, Map<String, Object>> statsMap = reportMapper.getFilmStatsByMonth(params);
        Map<String, Object> stats = new HashMap<>();
        if (statsMap != null && !statsMap.isEmpty()) {
            stats = statsMap.values().iterator().next();
        }

        log.info("电影统计原始结果: {}", stats);

        return MonthlyStatsVO.builder()
                .filmWatchedCount(getIntValue(stats.get("watchedCount")))
                .filmWatchingCount(getIntValue(stats.get("watchingCount")))
                .filmWantCount(getIntValue(stats.get("wantCount")))
                .filmReviewCount(getIntValue(stats.get("reviewCount")))
                .filmAverageRating(getDoubleValue(stats.get("averageRating")))
                .favoriteFilms(getFavoriteItems(params, "film"))
                .favoriteDirectors(getFavoriteItems(params, "director"))
                .favoriteActors(getFavoriteItems(params, "actor"))
                .favoriteFilmCategories(getFavoriteItems(params, "category"))
                .build();
    }

    /**
     * 生成音乐统计数据 - 返回 MonthlyStatsVO
     */
    private MonthlyStatsVO generateMusicStats(Long userId, MonthlyReportGenerateDTO generateDTO) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("startDate", getStartDate(generateDTO));
        params.put("endDate", getEndDate(generateDTO));

        log.info("音乐统计时间范围: {} 至 {}", params.get("startDate"), params.get("endDate"));

        Map<String, Map<String, Object>> statsMap = reportMapper.getMusicStatsByMonth(params);
        Map<String, Object> stats = new HashMap<>();
        if (statsMap != null && !statsMap.isEmpty()) {
            stats = statsMap.values().iterator().next();
        }

        log.info("音乐统计原始结果: {}", stats);

        return MonthlyStatsVO.builder()
                .musicListenedCount(getIntValue(stats.get("listenedCount")))
                .musicListeningCount(getIntValue(stats.get("listeningCount")))
                .musicWantCount(getIntValue(stats.get("wantCount")))
                .musicReviewCount(getIntValue(stats.get("reviewCount")))
                .musicAverageRating(getDoubleValue(stats.get("averageRating")))
                .favoriteMusics(getFavoriteItems(params, "music"))
                .favoriteSingers(getFavoriteItems(params, "singer"))
                .favoriteAlbums(getFavoriteItems(params, "album"))
                .favoriteMusicCategories(getFavoriteItems(params, "category"))
                .build();
    }

    /**
     * 生成总览数据 - 返回 MonthlyStatsVO
     */
    private MonthlyStatsVO generateOverview(Long userId, MonthlyReportGenerateDTO generateDTO,
                                            MonthlyStatsVO bookStats,
                                            MonthlyStatsVO filmStats,
                                            MonthlyStatsVO musicStats) {
        int totalWorks = bookStats.getBookReadCount() + filmStats.getFilmWatchedCount() + musicStats.getMusicListenedCount();
        int totalReviews = bookStats.getBookReviewCount() + filmStats.getFilmReviewCount() + musicStats.getMusicReviewCount();

        // 计算平均评分
        double totalRating = 0;
        int ratingCount = 0;
        if (bookStats.getBookAverageRating() > 0) {
            totalRating += bookStats.getBookAverageRating();
            ratingCount++;
        }
        if (filmStats.getFilmAverageRating() > 0) {
            totalRating += filmStats.getFilmAverageRating();
            ratingCount++;
        }
        if (musicStats.getMusicAverageRating() > 0) {
            totalRating += musicStats.getMusicAverageRating();
            ratingCount++;
        }
        double avgRating = ratingCount > 0 ? totalRating / ratingCount : 0;

        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("startDate", getStartDate(generateDTO));
        params.put("endDate", getEndDate(generateDTO));

        // 获取活跃天数
        Integer activeDays = reportMapper.getActiveDays(params);
        if (activeDays == null) activeDays = 0;

        // 获取每日分布 - 返回的是 Map<Integer, Map<String, Object>>
        Map<Integer, Map<String, Object>> dailyStatsMap = reportMapper.getDailyDistribution(params);
        Map<String, Integer> dailyDistribution = new LinkedHashMap<>();

        // 初始化当月所有日期
        int daysInMonth = getEndDate(generateDTO).getDayOfMonth();
        for (int day = 1; day <= daysInMonth; day++) {
            dailyDistribution.put(String.valueOf(day), 0);
        }

        // 填充有数据的日期
        if (dailyStatsMap != null) {
            for (Map.Entry<Integer, Map<String, Object>> entry : dailyStatsMap.entrySet()) {
                dailyDistribution.put(entry.getKey().toString(), getIntValue(entry.getValue().get("count")));
            }
        }

        // 获取类型分布
        Map<String, Integer> typeDistribution = new LinkedHashMap<>();
        typeDistribution.put("图书", bookStats.getBookReadCount());
        typeDistribution.put("电影", filmStats.getFilmWatchedCount());
        typeDistribution.put("音乐", musicStats.getMusicListenedCount());

        return MonthlyStatsVO.builder()
                .totalWorks(totalWorks)
                .totalReviews(totalReviews)
                .totalAverageRating(avgRating)
                .activeDays(activeDays)
                .dailyDistribution(dailyDistribution)
                .typeDistribution(typeDistribution)
                .conclusion(generateConclusion(totalWorks))
                .build();
    }

    /**
     * 获取最爱项目 - 转换为 FavoriteItemVO 列表
     */
    private List<MonthlyStatsVO.FavoriteItemVO> getFavoriteItems(Map<String, Object> params, String type) {
        params.put("type", type);
        Map<String, Map<String, Object>> itemsMap = reportMapper.getFavoriteItems(params);

        List<MonthlyStatsVO.FavoriteItemVO> result = new ArrayList<>();
        if (itemsMap != null) {
            for (Map<String, Object> item : itemsMap.values()) {
                result.add(MonthlyStatsVO.FavoriteItemVO.builder()
                        .id(getLongValue(item.get("id")))
                        .name(item.get("name") != null ? item.get("name").toString() : "")
                        .count(getIntValue(item.get("count")))
                        .cover(item.get("cover") != null ? item.get("cover").toString() : null)
                        .build());
            }
        }

        return result;
    }

    /**
     * 转换为 MonthlyReportVO.BookStatsVO
     */
    private MonthlyReportVO.BookStatsVO convertToBookStatsVO(MonthlyStatsVO stats) {
        return MonthlyReportVO.BookStatsVO.builder()
                .readCount(stats.getBookReadCount())
                .readingCount(stats.getBookReadingCount())
                .wantCount(stats.getBookWantCount())
                .reviewCount(stats.getBookReviewCount())
                .averageRating(stats.getBookAverageRating())
                .favoriteBooks(convertToFavoriteItemVOList(stats.getFavoriteBooks()))
                .favoriteAuthors(convertToFavoriteItemVOList(stats.getFavoriteAuthors()))
                .favoriteCategories(convertToFavoriteItemVOList(stats.getFavoriteBookCategories()))
                .build();
    }

    /**
     * 转换为 MonthlyReportVO.FilmStatsVO
     */
    private MonthlyReportVO.FilmStatsVO convertToFilmStatsVO(MonthlyStatsVO stats) {
        return MonthlyReportVO.FilmStatsVO.builder()
                .watchedCount(stats.getFilmWatchedCount())
                .watchingCount(stats.getFilmWatchingCount())
                .wantCount(stats.getFilmWantCount())
                .reviewCount(stats.getFilmReviewCount())
                .averageRating(stats.getFilmAverageRating())
                .favoriteFilms(convertToFavoriteItemVOList(stats.getFavoriteFilms()))
                .favoriteDirectors(convertToFavoriteItemVOList(stats.getFavoriteDirectors()))
                .favoriteActors(convertToFavoriteItemVOList(stats.getFavoriteActors()))
                .favoriteCategories(convertToFavoriteItemVOList(stats.getFavoriteFilmCategories()))
                .build();
    }

    /**
     * 转换为 MonthlyReportVO.MusicStatsVO
     */
    private MonthlyReportVO.MusicStatsVO convertToMusicStatsVO(MonthlyStatsVO stats) {
        return MonthlyReportVO.MusicStatsVO.builder()
                .listenedCount(stats.getMusicListenedCount())
                .listeningCount(stats.getMusicListeningCount())
                .wantCount(stats.getMusicWantCount())
                .reviewCount(stats.getMusicReviewCount())
                .averageRating(stats.getMusicAverageRating())
                .favoriteMusics(convertToFavoriteItemVOList(stats.getFavoriteMusics()))
                .favoriteSingers(convertToFavoriteItemVOList(stats.getFavoriteSingers()))
                .favoriteAlbums(convertToFavoriteItemVOList(stats.getFavoriteAlbums()))
                .favoriteCategories(convertToFavoriteItemVOList(stats.getFavoriteMusicCategories()))
                .build();
    }

    /**
     * 转换为 MonthlyReportVO.OverviewVO
     */
    private MonthlyReportVO.OverviewVO convertToOverviewVO(MonthlyStatsVO stats) {
        return MonthlyReportVO.OverviewVO.builder()
                .totalWorks(stats.getTotalWorks())
                .totalReviews(stats.getTotalReviews())
                .totalRating(stats.getTotalAverageRating())
                .activeDays(stats.getActiveDays())
                .dailyDistribution(stats.getDailyDistribution())
                .typeDistribution(stats.getTypeDistribution())
                .conclusion(stats.getConclusion())
                .build();
    }

    /**
     * 转换 FavoriteItemVO 列表
     */
    private List<MonthlyReportVO.FavoriteItemVO> convertToFavoriteItemVOList(
            List<MonthlyStatsVO.FavoriteItemVO> sourceList) {
        if (sourceList == null) return new ArrayList<>();

        return sourceList.stream()
                .map(item -> MonthlyReportVO.FavoriteItemVO.builder()
                        .id(item.getId())
                        .name(item.getName())
                        .count(item.getCount())
                        .cover(item.getCover())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 生成摘要 - 使用 MonthlyStatsVO
     */
    private String generateSummary(MonthlyStatsVO overview) {
        return String.format("本月你共完成了%d部作品，发表了%d条评价，平均评分%.1f分。",
                overview.getTotalWorks(), overview.getTotalReviews(), overview.getTotalAverageRating());
    }

    /**
     * 生成总结语
     */
    private String generateConclusion(int totalWorks) {
        if (totalWorks == 0) {
            return ReportConstants.CONCLUSION_EMPTY;
        } else if (totalWorks < 5) {
            return String.format(ReportConstants.CONCLUSION_QUIET, totalWorks);
        } else if (totalWorks < 15) {
            return String.format(ReportConstants.CONCLUSION_MODERATE, totalWorks);
        } else {
            return String.format(ReportConstants.CONCLUSION_ACTIVE, totalWorks);
        }
    }

    /**
     * 转换为VO
     */
    private MonthlyReportVO convertToVO(MonthlyReport report) {
        MonthlyReportVO vo = new MonthlyReportVO();
        BeanUtils.copyProperties(report, vo);

        // 解析JSON数据
        if (report.getBookStats() != null) {
            vo.setBookStats(JSON.parseObject(report.getBookStats(), MonthlyReportVO.BookStatsVO.class));
        }
        if (report.getFilmStats() != null) {
            vo.setFilmStats(JSON.parseObject(report.getFilmStats(), MonthlyReportVO.FilmStatsVO.class));
        }
        if (report.getMusicStats() != null) {
            vo.setMusicStats(JSON.parseObject(report.getMusicStats(), MonthlyReportVO.MusicStatsVO.class));
        }
        if (report.getOverview() != null) {
            vo.setOverview(JSON.parseObject(report.getOverview(), MonthlyReportVO.OverviewVO.class));
        }

        return vo;
    }

    /**
     * 转换为列表VO
     */
    private MonthlyReportListVO convertToListVO(MonthlyReport report) {
        MonthlyReportListVO vo = new MonthlyReportListVO();
        BeanUtils.copyProperties(report, vo);

        if (report.getOverview() != null) {
            MonthlyReportVO.OverviewVO overview = JSON.parseObject(report.getOverview(),
                    MonthlyReportVO.OverviewVO.class);
            vo.setTotalWorks(overview.getTotalWorks());
            vo.setTotalReviews(overview.getTotalReviews());
        }

        return vo;
    }

    /**
     * 清除报告相关缓存
     */
    private void clearReportCache(Long userId) {
        String latestKey = ReportConstants.CACHE_KEY_LATEST + userId;
        redisTemplate.delete(latestKey);
        
        // 清除列表缓存
        // 使用 keys 模糊匹配删除列表缓存
        Set<String> keys = redisTemplate.keys(ReportConstants.CACHE_KEY_LIST + userId + ":*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    private Integer getIntValue(Object obj) {
        if (obj == null) return 0;
        if (obj instanceof Number) return ((Number) obj).intValue();
        if (obj instanceof String) {
            try {
                return Integer.parseInt((String) obj);
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }

    private Long getLongValue(Object obj) {
        if (obj == null) return 0L;
        if (obj instanceof Number) return ((Number) obj).longValue();
        if (obj instanceof String) {
            try {
                return Long.parseLong((String) obj);
            } catch (NumberFormatException e) {
                return 0L;
            }
        }
        return 0L;
    }

    private Double getDoubleValue(Object obj) {
        if (obj == null) return 0.0;
        if (obj instanceof Number) return ((Number) obj).doubleValue();
        if (obj instanceof String) {
            try {
                return Double.parseDouble((String) obj);
            } catch (NumberFormatException e) {
                return 0.0;
            }
        }
        return 0.0;
    }
}