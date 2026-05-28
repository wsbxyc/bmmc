package com.edu.b_f_m_share.service;

import com.edu.b_f_m_share.dto.*;
import com.edu.b_f_m_share.vo.UserInfoVO;
import org.springframework.stereotype.Service;

@Service
public interface UserService {

    /**
     * 发送注册验证码
     */
    void sendRegisterCode(EmailCodeDTO emailCodeDTO);
    /**
     * 提交注册信息（含验证码验证）
     */
    UserInfoVO register(UserRegisterDTO userRegisterDTO);
    /**
     * 用户登录
     */
    UserInfoVO login(UserLoginDTO userLoginDTO);
    /**
     * 查询个人中心信息
     */
    UserInfoVO getCenterInfo(Long id);
    /**
     * 修改个人信息
     */
    UserInfoVO updateCenterInfo(Long id,UserInfoUpdateDTO userInfoUpdateDTO);
    UserInfoVO getPublicProfile(Long currentUserId, Long targetUserId);
    void updatePrivacy(Long userId, Integer profileVisible);
    /**
     * 发送修改密码验证码
     */
    void sendPwdCode(EmailCodeDTO emailCodeDTO);
    /**
     * 修改密码
     */
    void updatePassword(Long id,UserPasswordUpdateDTO userPasswordUpdateDTO);

    /**
     * 退出登录
     * @param userId
     * @param token
     */

    void logout(Long userId, String token);
}
