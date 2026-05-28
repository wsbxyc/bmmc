package com.edu.b_f_m_share.service.impl;

import com.edu.b_f_m_share.constant.MessageConstant;
import com.edu.b_f_m_share.constant.RedisConstant;
import com.edu.b_f_m_share.dto.AdminLoginDTO;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.entity.Moment;
import com.edu.b_f_m_share.entity.Report;
import com.edu.b_f_m_share.entity.User;
import com.edu.b_f_m_share.exception.BusinessException;
import com.edu.b_f_m_share.mapper.AdminMapper;
import com.edu.b_f_m_share.mapper.UserMapper;
import com.edu.b_f_m_share.service.AdminService;
import com.edu.b_f_m_share.vo.AdminVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import com.edu.b_f_m_share.constant.ViolationTipsConstant;
import com.edu.b_f_m_share.constant.RedisConstant;
import com.edu.b_f_m_share.entity.Comment;
import com.edu.b_f_m_share.mapper.CommentMapper;
import com.edu.b_f_m_share.mapper.MomentMapper;
import com.edu.b_f_m_share.service.CommentService;
import com.edu.b_f_m_share.service.BookService;
import com.edu.b_f_m_share.service.FilmService;
import com.edu.b_f_m_share.service.MusicService;
import java.util.ArrayList;
import java.util.Set;

/**
 * 管理员服务实现类
 */
@Service
@Slf4j
public class AdminServiceImpl implements AdminService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private MomentMapper momentMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private CommentService commentService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private BookService bookService;

    @Autowired
    private FilmService filmService;

    @Autowired
    private MusicService musicService;

    private static final String SALT = "b_f_m_share_salt_2024";

    /**
     * 管理员登录
     * Redis应用：缓存Token
     */
    @Override
    public AdminVO login(AdminLoginDTO loginDTO) {
        // 1. 查询用户
        User user = userMapper.getByUsername(loginDTO.getAccount());
        if (user == null) {
            // 尝试邮箱登录
            user = userMapper.getByEmail(loginDTO.getAccount());
        }

        if (user == null) {
            throw BusinessException.userNotExist("账号不存在");
        }

        // 2. 校验权限 (0=普通用户, 1=管理员)
        if (user.getUserType() != 1) {
            throw BusinessException.operateFailed("无管理员权限");
        }

        // 3. 校验密码
        String encryptedPassword = DigestUtils.md5DigestAsHex(
                (SALT + loginDTO.getPassword()).getBytes(StandardCharsets.UTF_8)
        );
        if (!encryptedPassword.equals(user.getPassword())) {
            throw BusinessException.passwordError("密码错误");
        }

        // 4. 生成Token
        String token = UUID.randomUUID().toString().replace("-", "");

        // 5. 尝试存入Redis (Key=admin:token:{token}, Value=userId, Expire=2h)
        try {
            String key = RedisConstant.ADMIN_TOKEN_PREFIX + token;
            redisTemplate.opsForValue().set(key, user.getId(), RedisConstant.ADMIN_TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);
            log.info("管理员Token已存入Redis: {}", token);
        } catch (Exception e) {
            log.warn("Redis不可用，管理员Token无法缓存，但仍允许登录: {}", e.getMessage());
        }

        return AdminVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .avatar(user.getAvatar())
                .token(token)
                .build();
    }

    /**
     * 退出登录
     * Redis应用：删除Token
     */
    @Override
    public void logout(String token) {
        String key = RedisConstant.ADMIN_TOKEN_PREFIX + token;
        redisTemplate.delete(key);
    }

    /**
     * 获取首页统计数据
     * Redis应用：缓存统计数据
     */
    @Override
    public Map<String, Object> getHomeStats() {
        String key = RedisConstant.ADMIN_STATS_KEY;

        // 1. 尝试从Redis获取
        Map<String, Object> stats = (Map<String, Object>) redisTemplate.opsForValue().get(key);
        if (stats != null) {
            return stats;
        }

        // 2. Redis无数据，查询数据库
        long userCount = adminMapper.countUsers();
        long momentCount = adminMapper.countMoments();
        long reportCount = adminMapper.countReports();
        long bookCount = adminMapper.countBooks();
        long filmCount = adminMapper.countFilms();
        long musicCount = adminMapper.countMusics();
        long pendingMomentCount = adminMapper.countPendingMoments();
        long pendingCommentCount = adminMapper.countPendingComments();
        long auditCount = pendingMomentCount + pendingCommentCount;

        stats = new HashMap<>();
        stats.put("userCount", userCount);
        stats.put("momentCount", momentCount);
        stats.put("reportCount", reportCount);
        stats.put("bookCount", bookCount);
        stats.put("filmCount", filmCount);
        stats.put("musicCount", musicCount);
        stats.put("auditCount", auditCount);

        // 3. 存入Redis (有效期10分钟)
        redisTemplate.opsForValue().set(key, stats, RedisConstant.ADMIN_STATS_EXPIRE_MINUTES, TimeUnit.MINUTES);

        return stats;
    }

    /**
     * 用户管理 - 列表
     */
    @Override
    public Map<String, Object> getUserList(PageQueryDTO pageQueryDTO, String keyword) {
        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();
        List<User> list = adminMapper.selectUserList(keyword, offset, pageQueryDTO.getPageSize());
        long total = adminMapper.countUserList(keyword);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    /**
     * 用户管理 - 禁用/解禁
     * 禁用规则：第n次禁用时长=2^(n-1)天
     * Redis应用：缓存禁用用户ID列表
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void banUser(Long userId, Integer type) {
        User user = userMapper.getById(userId);
        if (user == null) {
            throw BusinessException.userNotExist("用户不存在");
        }

        if (type == 1) { // 禁用
            user.setStatus(1);
            // 计算禁用时长
            int violateCount = user.getViolateCount() == null ? 0 : user.getViolateCount();
            int days = (int) Math.pow(2, violateCount); // 2^n
            user.setDisableEndTime(LocalDateTime.now().plusDays(days));
            user.setViolateCount(violateCount + 1);

            // 更新Redis禁用列表
            redisTemplate.opsForSet().add(RedisConstant.BANNED_USER_LIST_KEY, userId);
        } else { // 解禁
            user.setStatus(0);
            user.setDisableEndTime(null);
            
            // 从Redis禁用列表移除
            redisTemplate.opsForSet().remove(RedisConstant.BANNED_USER_LIST_KEY, userId);
        }

        adminMapper.updateUserStatus(user);
    }

    /**
     * 动态管理 - 列表
     */
    @Override
    public Map<String, Object> getMomentList(PageQueryDTO pageQueryDTO, String keyword) {
        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();
        List<Moment> list = adminMapper.selectMomentList(keyword, offset, pageQueryDTO.getPageSize());
        long total = adminMapper.countMomentList(keyword);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    /**
     * 动态管理 - 删除
     */
    @Override
    public void deleteMoment(Long momentId) {
        adminMapper.deleteMoment(momentId);
    }

    /**
     * 举报管理 - 列表
     */
    @Override
    public Map<String, Object> getReportList(PageQueryDTO pageQueryDTO, Integer status) {
        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();
        List<Report> list = adminMapper.selectReportList(status, offset, pageQueryDTO.getPageSize());
        long total = adminMapper.countReportList(status);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    /**
     * 举报管理 - 审核
     * status: 1=违规(删除内容), 2=驳回(保留内容)
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditReport(Long reportId, Integer status, Long adminId) {
        // 1. 查询举报信息
        Report report = adminMapper.getReportById(reportId);
        if (report == null) {
            throw BusinessException.operateFailed("举报不存在");
        }

        // 2. 更新举报状态
        adminMapper.updateReportStatus(reportId, status, adminId);

        // 3. 如果违规，删除对应内容
        if (status == 1) { // 违规
            if (report.getTargetType() == 1) { // 动态
                adminMapper.deleteMoment(report.getTargetId());
            } else if (report.getTargetType() == 2) { // 评论
                // 获取评论信息用于更新统计
                Comment comment = commentMapper.getById(report.getTargetId());
                if (comment != null) {
                    // 删除评论及其回复
                    adminMapper.deleteComment(report.getTargetId());
                    adminMapper.deleteCommentReplies(report.getTargetId());
                    
                    // 根据评论类型更新对应目标的统计
                    if (comment.getTargetType() != null && comment.getTargetType() == 0) {
                        // 动态评论 - 更新动态评论数
                        momentMapper.decrementCommentCount(comment.getTargetId());
                    } else if (comment.getTargetType() != null && (comment.getTargetType() == 1 || comment.getTargetType() == 2 || comment.getTargetType() == 3)) {
                        // 书影音评论 - 更新对应统计
                        Integer targetType = comment.getTargetType();
                        Long targetId = comment.getTargetId();
                        if (targetType == 1) { // 图书
                            bookService.updateBookCommentCount(targetId, -1);
                            bookService.updateBookAverageScore(targetId);
                        } else if (targetType == 2) { // 电影
                            filmService.updateFilmCommentCount(targetId, -1);
                            filmService.updateFilmAverageScore(targetId);
                        } else if (targetType == 3) { // 音乐
                            musicService.updateMusicCommentCount(targetId, -1);
                            musicService.updateMusicAverageScore(targetId);
                        }
                        // 清除评论缓存
                        clearCommentCache(targetType, targetId);
                    }
                }
            } else if (report.getTargetType() == 3) { // 用户
                // 禁用用户
                banUser(report.getTargetId(), 1);
            }
        }
    }

    /**
     * 审核管理 - 获取待审核列表
     */
    @Override
    public Map<String, Object> getAuditList(PageQueryDTO pageQueryDTO, Integer type) {
        int offset = (pageQueryDTO.getPageNum() - 1) * pageQueryDTO.getPageSize();
        List<Map<String, Object>> resultList = new ArrayList<>();
        long total = 0;

        if (type == 0) { // 动态
            List<Moment> moments = adminMapper.selectPendingMoments(offset, pageQueryDTO.getPageSize());
            total = adminMapper.countPendingMoments();
            for (Moment m : moments) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", m.getId());
                item.put("content", m.getContent());
                item.put("userId", m.getUserId());
                item.put("violationWords", m.getViolationWords());
                item.put("createTime", m.getPublishTime());
                item.put("type", 0); // 动态
                resultList.add(item);
            }
        } else if (type == 1) { // 评论
            List<Comment> comments = adminMapper.selectPendingComments(offset, pageQueryDTO.getPageSize());
            total = adminMapper.countPendingComments();
            for (Comment c : comments) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", c.getId());
                item.put("content", c.getContent());
                item.put("userId", c.getUserId());
                item.put("violationWords", c.getViolationWords());
                item.put("createTime", c.getCreateTime());
                item.put("type", 1); // 评论
                resultList.add(item);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", resultList);
        result.put("total", total);
        return result;
    }

    /**
     * 审核管理 - 单条审核
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditContent(Long id, Integer type, Integer status) {
        // status: 1=通过, 2=驳回
        if (type == 0) { // 动态
            adminMapper.updateMomentAuditStatus(id, status);
            // 发送通知（模拟）
            log.info("动态{}审核完成，结果：{}", id, status == 1 ? "通过" : "驳回");
        } else if (type == 1) { // 评论
            adminMapper.updateCommentAuditStatus(id, status);
            log.info("评论{}审核完成，结果：{}", id, status == 1 ? "通过" : "驳回");
        }
    }

    /**
     * 审核管理 - 批量审核
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditContentBatch(Map<String, Object> params) {
        List<Integer> ids = (List<Integer>) params.get("ids");
        Integer type = (Integer) params.get("type");
        Integer status = (Integer) params.get("status");

        if (ids == null || ids.isEmpty()) {
            return;
        }

        List<Long> longIds = new ArrayList<>();
        for (Integer id : ids) {
            longIds.add(Long.valueOf(id));
        }

        if (type == 0) { // 动态
            adminMapper.batchUpdateMomentAuditStatus(longIds, status);
        } else if (type == 1) { // 评论
            adminMapper.batchUpdateCommentAuditStatus(longIds, status);
        }
    }

    /**
     * 清除评论相关缓存
     */
    private void clearCommentCache(Integer targetType, Long targetId) {
        if (targetType == null || targetId == null) {
            return;
        }

        String cachePattern = null;
        switch (targetType) {
            case 1: // 图书
                cachePattern = RedisConstant.BOOK_COMMENT_PREFIX + targetId + ":*";
                break;
            case 2: // 电影
                cachePattern = RedisConstant.FILM_COMMENT_PREFIX + targetId + ":*";
                break;
            case 3: // 音乐
                cachePattern = RedisConstant.MUSIC_COMMENT_PREFIX + targetId + ":*";
                break;
            default:
                return;
        }

        try {
            Set<String> keys = stringRedisTemplate.keys(cachePattern);
            if (keys != null && !keys.isEmpty()) {
                stringRedisTemplate.delete(keys);
                log.info("清除评论缓存成功，pattern：{}，keys：{}", cachePattern, keys);
            }
        } catch (Exception e) {
            log.error("清除评论缓存失败，pattern：{}", cachePattern, e);
        }
    }
}
