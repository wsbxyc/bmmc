package com.edu.b_f_m_share.service.impl;

import com.edu.b_f_m_share.constant.MusicConstants;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.entity.Music;
import com.edu.b_f_m_share.exception.BusinessException;
import com.edu.b_f_m_share.mapper.MusicMapper;
import com.edu.b_f_m_share.service.MusicService;
import com.edu.b_f_m_share.vo.MusicVO;
import com.edu.b_f_m_share.dto.MusicActionDTO;
import com.edu.b_f_m_share.dto.CommentDTO;
import com.edu.b_f_m_share.util.CFRecommendUtils;
import com.edu.b_f_m_share.service.CommentService;
import com.edu.b_f_m_share.vo.CommentVO;
import com.edu.b_f_m_share.entity.Comment;
import com.edu.b_f_m_share.mapper.CommentMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.redis.core.RedisTemplate;
import java.util.concurrent.TimeUnit;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;

/**
 * 音乐服务实现类
 */
@Slf4j
@Service
public class MusicServiceImpl implements MusicService {

    @Autowired
    private MusicMapper musicMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private CommentService commentService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String MUSIC_CHART_CACHE_KEY = "music:chart:";
    private static final String MUSIC_DETAIL_CACHE_KEY = "music:detail:";
    private static final String MUSIC_STATS_CACHE_KEY = "music:stats:";
    private static final long CACHE_EXPIRE_MINUTES = 30;

    @Override
    public List<MusicVO> getMusicChart(Long userId, String chartType, PageQueryDTO pageQueryDTO) {
        if (chartType == null || chartType.trim().isEmpty()) {
            throw BusinessException.paramError("榜单类型不能为空");
        }

        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();
        String cacheKey = MUSIC_CHART_CACHE_KEY + chartType + ":" + offset + ":" + pageQueryDTO.getPageSize();

        // 1. 尝试从缓存获取
        Object cachedData = redisTemplate.opsForValue().get(cacheKey);
        if (cachedData != null) {
            if (cachedData instanceof String) {
                List<Music> cachedMusicList = JSON.parseObject((String) cachedData, new TypeReference<List<Music>>(){});
                return cachedMusicList.stream()
                        .map(music -> convertToVO(music, userId))
                        .collect(Collectors.toList());
            } else if (cachedData instanceof List) {
                 return ((List<Music>) cachedData).stream()
                        .map(music -> convertToVO(music, userId))
                        .collect(Collectors.toList());
            }
        }

        List<Music> musicList = musicMapper.getMusicChart(chartType, offset, pageQueryDTO.getPageSize());

        // 3. 存入缓存
        if (!musicList.isEmpty()) {
            redisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(musicList), CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }

        return musicList.stream()
                .map(music -> convertToVO(music, userId))
                .collect(Collectors.toList());
    }

    @Override
    public List<MusicVO> getRecommendMusics(Long userId) {
        int limit = 10;
        List<Music> recommendMusics = new ArrayList<>();
        
        // 1. 获取所有音乐评分数据 (targetType = 3)
        List<Comment> allComments = commentMapper.getAllRatingsByTargetType(3);
        
        // 2. 基于用户的协同过滤推荐
        List<Long> recommendIds = CFRecommendUtils.userBasedCollaborativeFiltering(userId, allComments, limit);
        
        // 3. 根据推荐ID获取音乐信息
        if (recommendIds != null && !recommendIds.isEmpty()) {
            for (Long id : recommendIds) {
                Music music = musicMapper.getById(id);
                if (music != null) {
                    recommendMusics.add(music);
                }
            }
        }
        
        // 4. 如果推荐数量不足，使用随机推荐补齐
        if (recommendMusics.size() < limit) {
            int remain = limit - recommendMusics.size();
            List<Music> randomMusics = musicMapper.getRecommendMusics(limit); // 多取一点防止重复
            for (Music music : randomMusics) {
                if (recommendMusics.size() >= limit) break;
                // 防止重复添加
                boolean exists = recommendMusics.stream().anyMatch(m -> m.getId().equals(music.getId()));
                if (!exists) {
                    recommendMusics.add(music);
                }
            }
        }
        
        return recommendMusics.stream()
                .map(music -> convertToVO(music, userId))
                .collect(Collectors.toList());
    }

    @Override
    public Long getMusicChartTotal(String chartType, PageQueryDTO pageQueryDTO) {
        if (chartType == null || chartType.trim().isEmpty()) {
            throw BusinessException.paramError("榜单类型不能为空");
        }
        return musicMapper.getMusicChartTotal(chartType);
    }

    @Override
    public List<MusicVO> getMusicByCategory(String category, PageQueryDTO pageQueryDTO) {
        if (category == null || category.trim().isEmpty()) {
            throw BusinessException.paramError("分类不能为空");
        }

        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();

        List<Music> musicList = musicMapper.getMusicByCategory(category, offset, pageQueryDTO.getPageSize());
        
        return musicList.stream()
                .map(music -> convertToVO(music, null)) 
                .collect(Collectors.toList());
    }

    @Override
    public Long getMusicByCategoryTotal(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw BusinessException.paramError("分类不能为空");
        }
        return musicMapper.getMusicCountByCategory(category);
    }

    @Override
    public MusicVO getMusicDetail(Long userId, Long musicId) {
        if (musicId == null) {
            throw BusinessException.paramError("音乐ID不能为空");
        }

        String cacheKey = MUSIC_DETAIL_CACHE_KEY + musicId;
        Music music = null;

        // 1. 尝试从缓存获取
        Object cachedData = redisTemplate.opsForValue().get(cacheKey);
        if (cachedData != null) {
            if (cachedData instanceof String) {
                music = JSON.parseObject((String) cachedData, Music.class);
            } else if (cachedData instanceof Music) {
                music = (Music) cachedData;
            } else {
                 music = JSON.parseObject(JSON.toJSONString(cachedData), Music.class);
            }
        } else {
            // 2. 缓存未命中，查数据库
            music = musicMapper.getById(musicId);
            if (music == null) {
                throw BusinessException.resourceNotFound("音乐不存在");
            }
            // 3. 存入缓存
            redisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(music), CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }

        return convertToVO(music, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserMusicStatus(Long userId, Long musicId, Integer status) {
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        if (musicId == null) {
            throw BusinessException.paramError("音乐ID不能为空");
        }

        Music music = musicMapper.getById(musicId);
        if (music == null) {
            throw BusinessException.resourceNotFound("音乐不存在");
        }

        if (status != null && status != 0) {
            if (status < MusicConstants.STATUS_WANT_TO_LISTEN || status > MusicConstants.STATUS_LISTENED) {
                throw BusinessException.paramError("无效的状态值，状态必须为1-想听，2-在听，3-听过，0-取消标记");
            }
        }

        Integer currentStatus = musicMapper.getUserMusicStatus(userId, musicId);

        try {
            if (status == null || status == 0) {
                if (currentStatus != null) {
                    musicMapper.deleteUserMusic(userId, musicId);
                    log.info("用户{}取消标记音乐{}", userId, musicId);
                }
            } else {
                if (currentStatus == null) {
                    musicMapper.insertUserMusic(userId, musicId, status);
                    log.info("用户{}新增音乐状态：{}", userId, status);
                } else {
                    musicMapper.updateUserMusic(userId, musicId, status);
                    log.info("用户{}更新音乐状态：{} -> {}", userId, currentStatus, status);
                }
            }
        } catch (Exception e) {
            log.error("更新用户音乐状态失败，userId：{}，musicId：{}，status：{}", userId, musicId, status, e);
            throw BusinessException.operateFailed("更新音乐状态失败");
        }
    }

    @Override
    public Integer getUserMusicStatus(Long userId, Long musicId) {
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        if (musicId == null) {
            throw BusinessException.paramError("音乐ID不能为空");
        }

        Integer status = musicMapper.getUserMusicStatus(userId, musicId);
        return status != null ? status : MusicConstants.STATUS_NONE;
    }

    @Override
    public List<MusicVO> getUserMusicListByStatus(Long userId, Integer status, PageQueryDTO pageQueryDTO) {
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        // 允许 status 为 0 或 null，表示查询所有
        if (status != null && status != 0 && (status < MusicConstants.STATUS_WANT_TO_LISTEN || status > MusicConstants.STATUS_LISTENED)) {
            throw BusinessException.paramError("无效的状态值");
        }

        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();

        List<Music> musicList = musicMapper.getUserMusicListByStatus(
                userId, status, offset, pageQueryDTO.getPageSize());

        return musicList.stream()
                .map(music -> convertToVO(music, userId))
                .collect(Collectors.toList());
    }

    @Override
    public Long getUserMusicCountByStatus(Long userId, Integer status) {
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        // 允许 status 为 0 或 null，表示查询所有
        if (status != null && status != 0 && (status < MusicConstants.STATUS_WANT_TO_LISTEN || status > MusicConstants.STATUS_LISTENED)) {
            throw BusinessException.paramError("无效的状态值");
        }

        return musicMapper.getUserMusicCountByStatus(userId, status);
    }

    @Override
    public Map<String, Object> getMusicStats(Long musicId) {
        if (musicId == null) {
            throw BusinessException.paramError("音乐ID不能为空");
        }

        String cacheKey = MUSIC_STATS_CACHE_KEY + musicId;

        // 1. 尝试从缓存获取
        Object cachedData = redisTemplate.opsForValue().get(cacheKey);
        if (cachedData != null) {
            if (cachedData instanceof String) {
                return JSON.parseObject((String) cachedData, new TypeReference<Map<String, Object>>(){});
            } else if (cachedData instanceof Map) {
                return (Map<String, Object>) cachedData;
            } else {
                 return JSON.parseObject(JSON.toJSONString(cachedData), new TypeReference<Map<String, Object>>(){});
            }
        }

        // 先检查音乐是否存在
        Music music = musicMapper.getById(musicId);
        if (music == null) {
            throw BusinessException.resourceNotFound("音乐不存在");
        }

        try {
            // 构建返回的统计信息Map
            Map<String, Object> stats = new HashMap<>();

            // 1. 获取音乐基本信息
            stats.put("id", music.getId()); // 统一使用id
            stats.put("musicId", music.getId());
            stats.put("musicName", music.getMusicName());
            stats.put("singer", music.getSinger());
            stats.put("album", music.getAlbum());
            stats.put("cover", music.getCoverUrl());
            stats.put("coverUrl", music.getCoverUrl());
            // musicUrl 已移除
            stats.put("intro", music.getIntro());
            stats.put("description", music.getIntro());
            stats.put("category", music.getCategory());
            stats.put("duration", music.getDuration());

            // 2. 获取统计信息 - 优先从music表的冗余字段获取
            stats.put("averageScore", music.getAverageScore() != null ? music.getAverageScore() : 0.0);
            stats.put("commentCount", music.getCommentCount() != null ? music.getCommentCount() : 0);

            // 3. 获取实时评论数和平均评分（从评论表）
            try {
                // Integer realtimeCommentCount = musicMapper.getCommentCount(musicId);
                // stats.put("realtimeCommentCount", realtimeCommentCount != null ? realtimeCommentCount : 0);
                stats.put("realtimeCommentCount", music.getCommentCount() != null ? music.getCommentCount() : 0);

                // Double realtimeAvgRating = musicMapper.getAverageRating(musicId);
                // stats.put("realtimeAvgRating", realtimeAvgRating != null ? realtimeAvgRating : 0.0);
                stats.put("realtimeAvgRating", music.getAverageScore() != null ? music.getAverageScore() : 0.0);

                // 获取评分分布
                List<Map<String, Object>> ratingDistribution = musicMapper.getRatingDistribution(musicId);
                stats.put("ratingDistribution", ratingDistribution != null ? ratingDistribution : new java.util.ArrayList<>());
            } catch (Exception e) {
                log.warn("获取音乐实时评论统计失败，musicId：{}", musicId, e);
                stats.put("realtimeCommentCount", 0);
                stats.put("realtimeAvgRating", 0.0);
                stats.put("ratingDistribution", new java.util.ArrayList<>());
            }

            // 4. 获取用户状态统计
            try {
                Integer wantCount = musicMapper.getUserCountByStatus(musicId, MusicConstants.STATUS_WANT_TO_LISTEN);
                Integer listeningCount = musicMapper.getUserCountByStatus(musicId, MusicConstants.STATUS_LISTENING);
                Integer listenedCount = musicMapper.getUserCountByStatus(musicId, MusicConstants.STATUS_LISTENED);

                stats.put("wantCount", wantCount != null ? wantCount : 0);
                stats.put("listeningCount", listeningCount != null ? listeningCount : 0);
                stats.put("listenedCount", listenedCount != null ? listenedCount : 0);
            } catch (Exception e) {
                log.warn("获取音乐用户状态统计失败，musicId：{}", musicId, e);
                stats.put("wantCount", 0);
                stats.put("listeningCount", 0);
                stats.put("listenedCount", 0);
            }

            // 5. 添加时间信息
            stats.put("createTime", music.getCreateTime());
            stats.put("updateTime", music.getUpdateTime());

            // 补充 ratingCount 字段，前端界面需要
            stats.put("ratingCount", music.getCommentCount() != null ? music.getCommentCount() : 0);
            // 补充 avgScore 字段，前端界面需要
            stats.put("avgScore", music.getAverageScore() != null ? music.getAverageScore() : 0.0);

            // 存入缓存
            redisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(stats), CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);

            return stats;

        } catch (Exception e) {
            log.error("获取音乐统计数据失败，musicId：{}", musicId, e);
            throw BusinessException.systemError("获取音乐统计数据失败");
        }
    }

    @Override
    public void updateMusicCommentCount(Long musicId, int delta) {
        if (delta > 0) {
            musicMapper.incrementCommentCount(musicId);
        } else {
            musicMapper.decrementCommentCount(musicId);
        }
        clearMusicCache(musicId);
    }

    @Override
    public void updateMusicAverageScore(Long musicId) {
        Double avgRating = musicMapper.getAverageRating(musicId);
        if (avgRating != null) {
            double score = Math.round(avgRating * 10.0) / 10.0;
            musicMapper.updateRating(musicId, score);
        } else {
            musicMapper.updateRating(musicId, 0.0);
        }
        clearMusicCache(musicId);
    }
    /**
     * 清除音乐相关的缓存
     */
    private void clearMusicCache(Long musicId) {
        try {
            if (musicId != null) {
                redisTemplate.delete(MUSIC_DETAIL_CACHE_KEY + musicId);
                redisTemplate.delete(MUSIC_STATS_CACHE_KEY + musicId);
            }
            java.util.Set<String> chartCacheKeys = redisTemplate.keys(MUSIC_CHART_CACHE_KEY + "*");
            if (chartCacheKeys != null && !chartCacheKeys.isEmpty()) {
                redisTemplate.delete(chartCacheKeys);
            }
        } catch (Exception e) {
            log.warn("清除音乐缓存失败，musicId：{}", musicId, e);
        }
    }


    @Transactional(rollbackFor = Exception.class)
    public void publishMusicComment(Long userId, MusicActionDTO musicActionDTO) {
        // 1. 调用通用评论服务发布评论（允许只评分不写评论）
        boolean hasContent = musicActionDTO.getContent() != null && !musicActionDTO.getContent().trim().isEmpty();
        boolean hasRating = musicActionDTO.getRating() != null && musicActionDTO.getRating() > 0;
        
        if (hasContent || hasRating) {
            CommentDTO commentDTO = CommentDTO.builder()
                    .userId(userId)
                    .targetType(3) // 3-音乐
                    .targetId(musicActionDTO.getMusicId())
                    .commentContent(musicActionDTO.getContent())
                    .rating(musicActionDTO.getRating())
                    .syncToMoment(musicActionDTO.getSyncToMoment())
                    .momentVisibility(musicActionDTO.getMomentVisibility())
                    .build();

            // 发布评论（Service内部已处理违禁词检测）
            try {
                CommentVO commentVO = commentService.publishComment(commentDTO);

                // 2. 如果评论审核不通过，记录日志
                if (commentVO.getAuditStatus() != null && commentVO.getAuditStatus() == 0) {
                    log.info("评论包含违禁词需审核，暂不更新音乐统计信息，用户ID：{}，音乐ID：{}", 
                            userId, musicActionDTO.getMusicId());
                }
            } catch (BusinessException e) {
                // 如果是违禁词异常，我们捕获它，不让整个事务回滚，因为我们还需要更新用户状态
                if (e.getCode() == 500 && e.getMessage().contains("违禁词")) {
                    log.warn("评论包含违禁词，发布失败，但继续更新用户状态");
                } else {
                    throw e;
                }
            }
        }

        // 3. 更新用户音乐状态
        updateUserMusicStatus(userId, musicActionDTO.getMusicId(), musicActionDTO.getStatus());
    }

    // ========== 管理员接口 ==========

    @Override
    public Map<String, Object> getMusicListAdmin(PageQueryDTO pageQueryDTO) {
        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();
        List<Music> musicList = musicMapper.getMusicList(offset, pageQueryDTO.getPageSize());
        Long total = musicMapper.getMusicTotal();

        List<MusicVO> voList = musicList.stream()
                .map(music -> convertToVO(music, null))
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("list", voList);
        result.put("total", total);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveMusic(MusicVO musicVO) {
        Music music = new Music();
        BeanUtils.copyProperties(musicVO, music);
        // 设置默认值
        if (music.getRankType() == null || music.getRankType() == 0) music.setRankType(3);
        if (music.getCommentCount() == null) music.setCommentCount(0);
        // BigDecimal 处理
        if (musicVO.getAverageScore() == null) {
            // music.setAverageScore(BigDecimal.ZERO); // 假设实体类用的是BigDecimal
        }
        musicMapper.insert(music);
        clearMusicCache(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMusic(MusicVO musicVO) {
        if (musicVO.getId() == null) {
            throw BusinessException.paramError("ID不能为空");
        }
        Music music = new Music();
        BeanUtils.copyProperties(musicVO, music);
        musicMapper.update(music);
        clearMusicCache(musicVO.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMusic(Long id) {
        musicMapper.delete(id);
        clearMusicCache(id);
    }

    // ========== 私有方法 ==========

    /**
     * 将Music实体转换为MusicVO
     */
    private MusicVO convertToVO(Music music, Long userId) {
        if (music == null) {
            return null;
        }

        MusicVO musicVO = new MusicVO();
        BeanUtils.copyProperties(music, musicVO);

        musicVO.setMusicId(music.getId());
        musicVO.setCover(music.getCoverUrl());
        musicVO.setCoverUrl(music.getCoverUrl());
        musicVO.setDescription(music.getIntro());

        // 获取实时评论数
        try {
            Integer commentCount = musicMapper.getCommentCount(music.getId());
            musicVO.setCommentCount(commentCount != null ? commentCount : 0);
        } catch (Exception e) {
            log.warn("获取音乐评论数失败，musicId：{}", music.getId());
            musicVO.setCommentCount(0);
        }

        // 设置用户状态
        if (userId != null) {
            try {
                Integer userStatus = musicMapper.getUserMusicStatus(userId, music.getId());
                musicVO.setUserStatus(userStatus != null ? userStatus : MusicConstants.STATUS_NONE);
            } catch (Exception e) {
                log.warn("获取用户音乐状态失败，userId：{}，musicId：{}", userId, music.getId());
                musicVO.setUserStatus(MusicConstants.STATUS_NONE);
            }
        } else {
            musicVO.setUserStatus(MusicConstants.STATUS_NONE);
        }

        // 设置各状态的人数统计
        try {
            musicVO.setWantCount(musicMapper.getUserCountByStatus(music.getId(), MusicConstants.STATUS_WANT_TO_LISTEN));
            musicVO.setListeningCount(musicMapper.getUserCountByStatus(music.getId(), MusicConstants.STATUS_LISTENING));
            musicVO.setListenedCount(musicMapper.getUserCountByStatus(music.getId(), MusicConstants.STATUS_LISTENED));
        } catch (Exception e) {
            log.warn("获取音乐状态统计失败，musicId：{}", music.getId());
            musicVO.setWantCount(0);
            musicVO.setListeningCount(0);
            musicVO.setListenedCount(0);
        }

        return musicVO;
    }
}
