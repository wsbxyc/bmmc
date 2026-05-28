package com.edu.b_f_m_share.service;

import com.edu.b_f_m_share.dto.MomentOperateDTO;
import com.edu.b_f_m_share.dto.MomentPublishDTO;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.vo.MomentVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 动态服务接口
 * 负责处理动态的核心业务逻辑
 * 注意：评论相关功能已移交给 CommentService
 */
@Service
public interface MomentService {

    /**
     * 发布动态
     */
    MomentVO publishMoment(MomentPublishDTO momentPublishDTO);

    /**
     * 查询动态列表（根据可见性过滤）
     */
    List<MomentVO> getMomentList(Long userId, Integer visibility, PageQueryDTO pageQueryDTO);

    /**
     * 获取动态总数
     */
    Long getMomentTotal(Long userId, Integer visibility, PageQueryDTO pageQueryDTO);

    /**
     * 查询好友动态列表
     */
    List<MomentVO> getFriendMoments(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 获取好友动态总数
     */
    Long getFriendMomentsTotal(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 查询仅自己可见的动态
     */
    List<MomentVO> getPrivateMoments(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 获取仅自己可见的动态总数
     */
    Long getPrivateMomentsTotal(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 查询动态详情（包含权限验证）
     */
    MomentVO getMomentDetail(Long userId, Long momentId);

    /**
     * 删除动态
     */
    void deleteMoment(Long userId, Long momentId);

    /**
     * 修改动态可见性
     */
    void updateVisibility(Long userId, Long momentId, Integer visibility);

    /**
     * 点赞动态
     */
    void likeMoment(MomentOperateDTO momentOperateDTO);

    /**
     * 取消点赞
     */
    void unlikeMoment(MomentOperateDTO momentOperateDTO);

    /**
     * 收藏动态
     */
    void collectMoment(MomentOperateDTO momentOperateDTO);

    /**
     * 取消收藏
     */
    void uncollectMoment(MomentOperateDTO momentOperateDTO);

    /**
     * 检查用户是否点赞
     */
    Boolean checkUserLiked(Long userId, Long momentId);

    /**
     * 检查用户是否收藏
     */
    Boolean checkUserCollected(Long userId, Long momentId);

    /**
     * 获取用户发布的动态列表（根据可见性过滤）
     */
    List<MomentVO> getUserMoments(Long currentUserId, Long targetUserId, Integer visibility, PageQueryDTO pageQueryDTO);

    /**
     * 获取用户发布的动态总数
     */
    Long getUserMomentsTotal(Long currentUserId, Long targetUserId, Integer visibility, PageQueryDTO pageQueryDTO);

    /**
     * 获取我点赞的动态
     */
    List<MomentVO> getMyLikedMoments(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 获取我点赞的动态总数
     */
    Long getMyLikedMomentsTotal(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 获取我收藏的动态
     */
    List<MomentVO> getMyCollectedMoments(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 获取我收藏的动态总数
     */
    Long getMyCollectedMomentsTotal(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 获取我评论过的动态
     * 注意：此方法需要调用 CommentService 获取数据
     */
    List<MomentVO> getMyCommentedMoments(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 获取我评论过的动态总数
     */
    Long getMyCommentedMomentsTotal(Long userId, PageQueryDTO pageQueryDTO);

    /**
     * 缓存热点动态
     */
    void cacheHotMoment(Long momentId, MomentVO momentVO);

    /**
     * 从缓存获取热点动态
     */
    MomentVO getHotMomentFromCache(Long momentId);
}