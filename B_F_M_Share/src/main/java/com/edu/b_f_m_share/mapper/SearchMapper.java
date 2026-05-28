package com.edu.b_f_m_share.mapper;

import com.edu.b_f_m_share.vo.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 统一搜索Mapper
 * 集中处理所有搜索相关的数据库查询
 */
@Mapper
public interface SearchMapper {

    // ========== 搜索建议相关 ==========

    /**
     * 获取动态搜索建议
     */
    List<String> selectMomentSuggestions(@Param("keyword") String keyword,
                                         @Param("limit") int limit);

    /**
     * 获取用户搜索建议
     */
    List<String> selectUserSuggestions(@Param("keyword") String keyword,
                                       @Param("limit") int limit);

    /**
     * 获取图书搜索建议
     */
    List<String> selectBookSuggestions(@Param("keyword") String keyword,
                                       @Param("limit") int limit);

    /**
     * 获取电影搜索建议
     */
    List<String> selectMovieSuggestions(@Param("keyword") String keyword,
                                        @Param("limit") int limit);

    /**
     * 获取音乐搜索建议
     */
    List<String> selectMusicSuggestions(@Param("keyword") String keyword,
                                        @Param("limit") int limit);


    // ========== 动态搜索相关 ==========

    /**
     * 搜索动态
     */
    List<MomentSimpleVO> searchMoments(@Param("keyword") String keyword,
                                       @Param("userId") Long userId,
                                       @Param("offset") int offset,
                                       @Param("limit") int limit);

    /**
     * 统计动态搜索结果数量
     */
    Long countSearchMoments(@Param("keyword") String keyword);


    // ========== 用户搜索相关 ==========

    /**
     * 搜索用户
     */
    List<UserSimpleVO> searchUsers(@Param("keyword") String keyword,
                                   @Param("userId") Long userId,
                                   @Param("offset") int offset,
                                   @Param("limit") int limit);

    /**
     * 统计用户搜索结果数量
     */
    Long countSearchUsers(@Param("keyword") String keyword);


    // ========== 图书搜索相关 ==========

    /**
     * 搜索图书
     */
    List<BookSimpleVO> searchBooks(@Param("keyword") String keyword,
                                   @Param("userId") Long userId,
                                   @Param("offset") int offset,
                                   @Param("limit") int limit);

    /**
     * 统计图书搜索结果数量
     */
    Long countSearchBooks(@Param("keyword") String keyword);


    // ========== 电影搜索相关 ==========

    /**
     * 搜索电影
     */
    List<FilmSimpleVO> searchMovies(@Param("keyword") String keyword,
                                    @Param("userId") Long userId,
                                    @Param("offset") int offset,
                                    @Param("limit") int limit);

    /**
     * 统计电影搜索结果数量
     */
    Long countSearchMovies(@Param("keyword") String keyword);


    // ========== 音乐搜索相关 ==========

    /**
     * 搜索音乐
     */
    List<MusicSimpleVO> searchMusics(@Param("keyword") String keyword,
                                     @Param("userId") Long userId,
                                     @Param("offset") int offset,
                                     @Param("limit") int limit);

    /**
     * 统计音乐搜索结果数量
     */
    Long countSearchMusics(@Param("keyword") String keyword);
    /**
     * 专门搜索用户（用于添加好友）- 返回更详细的好友相关信息
     */
    List<UserSimpleVO> searchUsersForFriend(@Param("keyword") String keyword,
                                            @Param("userId") Long userId,
                                            @Param("offset") int offset,
                                            @Param("limit") int limit);

    /**
     * 统计用户搜索结果数量（用于好友搜索）
     */
    Long countSearchUsersForFriend(@Param("keyword") String keyword);
}