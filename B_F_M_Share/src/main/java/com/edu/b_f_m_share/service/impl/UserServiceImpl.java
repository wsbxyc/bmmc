package com.edu.b_f_m_share.service.impl;

import com.edu.b_f_m_share.constant.MessageConstant;
import com.edu.b_f_m_share.constant.RedisConstant;
import com.edu.b_f_m_share.dto.*;
import com.edu.b_f_m_share.entity.User;
import com.edu.b_f_m_share.exception.BusinessException;
import com.edu.b_f_m_share.mapper.UserMapper;
import com.edu.b_f_m_share.service.UserService;
import com.edu.b_f_m_share.util.JwtUtil;
import com.edu.b_f_m_share.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final RedisTemplate<String, String> redisTemplate;

    // 密码加密盐值
    private static final String SALT = "b_f_m_share_salt_2024";

    /**
     * 发送注册验证码
     */
    @Override
    public void sendRegisterCode(EmailCodeDTO emailCodeDTO) {
        String email = emailCodeDTO.getEmail();
        log.info("检查邮箱是否可注册：{}", email);

        if (email == null || email.trim().isEmpty()) {
            throw BusinessException.paramError("邮箱不能为空");
        }

        User existUser = userMapper.getByEmail(email);
        if (existUser != null) {
            throw BusinessException.duplicateResource(MessageConstant.EMAIL_EXIST);
        }

        log.info("邮箱可注册：{}", email);
    }

    /**
     * 提交注册信息（含验证码验证）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoVO register(UserRegisterDTO userRegisterDTO) {
        log.info(String.format(MessageConstant.USER_REGISTER_LOG,
                userRegisterDTO.getUsername(), userRegisterDTO.getEmail()));

        String email = userRegisterDTO.getEmail();
        String username = userRegisterDTO.getUsername();
        String password = userRegisterDTO.getPassword();
        String emailCode = userRegisterDTO.getEmailCode();

        if (!StringUtils.hasText(email) || !StringUtils.hasText(username) ||
                !StringUtils.hasText(password) || !StringUtils.hasText(emailCode)) {
            throw BusinessException.paramError("注册信息不完整");
        }

        // 校验验证码
        String savedCode = redisTemplate.opsForValue().get(
                RedisConstant.CAPTCHA_PREFIX + email
        );
        if (savedCode == null || !savedCode.equals(emailCode)) {
            throw BusinessException.verifyCodeError(MessageConstant.VERIFICATION_CODE_ERROR);
        }

        // 检查邮箱是否已被注册
        User existUser = userMapper.getByEmail(email);
        if (existUser != null) {
            throw BusinessException.duplicateResource(MessageConstant.EMAIL_EXIST);
        }

        // 检查用户名是否已存在
        existUser = userMapper.getByUsername(username);
        if (existUser != null) {
            throw BusinessException.duplicateResource(MessageConstant.USERNAME_EXIST);
        }

        // 密码加密
        String encryptedPassword = DigestUtils.md5DigestAsHex(
                (SALT + password).getBytes(StandardCharsets.UTF_8)
        );

        // 创建用户
        User user = User.builder()
                .username(username)
                .email(email)
                .password(encryptedPassword)
                .avatar("https://default-avatar.com/default.png")
                .status(0) // 0-正常
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        userMapper.insert(user);

        // 注册成功后删除验证码
        redisTemplate.delete(RedisConstant.CAPTCHA_PREFIX + email);

        User savedUser = userMapper.getByEmail(email);

        // 使用JwtUtil生成token
        String token = JwtUtil.generateToken(savedUser.getId(), savedUser.getEmail());

        log.info("用户注册成功：{}", email);

        return UserInfoVO.builder()
                .id(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .avatar(savedUser.getAvatar())
                .status(savedUser.getStatus())
                .address(savedUser.getAddress())
                .sex(savedUser.getSex())
                .intro(savedUser.getIntro())
                .hobby(savedUser.getHobby())
                .fansCount(savedUser.getFansCount())
                .token(token)
                .createTime(savedUser.getCreateTime())
                .build();
    }
    /**
     * 用户登录
     * @param
     */
    @Override
    public UserInfoVO login(UserLoginDTO userLoginDTO) {
        log.info(String.format(MessageConstant.USER_LOGIN_LOG, userLoginDTO.getEmail()));

        // 参数校验
        validateLoginParams(userLoginDTO);

        String email = userLoginDTO.getEmail();
        String password = userLoginDTO.getPassword();
        String emailCode = userLoginDTO.getEmailCode();

        User user = userMapper.getByEmail(email);
        if (user == null) {
            throw BusinessException.userNotExist(MessageConstant.EMAIL_NOT_EXIST);
        }

        log.info("用户登录检查状态: userId={}, email={}, status={}, userType={}", 
                user.getId(), user.getEmail(), user.getStatus(), user.getUserType());

        if (user.getStatus() != null && user.getStatus() != 0) {
            log.error("用户登录失败：账号已被禁用，status={}", user.getStatus());
            LocalDateTime disableEndTime = user.getDisableEndTime();
            if (disableEndTime != null) {
                throw BusinessException.operateFailed("您的账号已被禁用，解禁时间：" + 
                    disableEndTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            } else {
                throw BusinessException.operateFailed("您的账号已被禁用");
            }
        }

        // 优先使用密码登录
        if (StringUtils.hasText(password)) {
            // 密码登录
            String encryptedPassword = DigestUtils.md5DigestAsHex(
                    (SALT + password).getBytes(StandardCharsets.UTF_8)
            );
            // 添加日志
            log.info("登录密码(加密后): {}", encryptedPassword);
            log.info("数据库密码: {}", user.getPassword());
            if (!encryptedPassword.equals(user.getPassword())) {
                throw BusinessException.passwordError(MessageConstant.PASSWORD_ERROR);
            }
            log.info("用户使用密码登录成功：{}", email);
        }
        else if (StringUtils.hasText(emailCode)) {
            // 验证码登录
            String savedCode = redisTemplate.opsForValue().get(
                    RedisConstant.CAPTCHA_PREFIX + email
            );
            if (savedCode == null || !savedCode.equals(emailCode)) {
                throw BusinessException.verifyCodeError(MessageConstant.VERIFICATION_CODE_ERROR);
            }
            redisTemplate.delete(RedisConstant.CAPTCHA_PREFIX + email);
            log.info("用户使用验证码登录成功：{}", email);
        }

        // 生成JWT令牌
        String token = JwtUtil.generateToken(user.getId(), user.getEmail());

        return UserInfoVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .status(user.getStatus())
                .sex(user.getSex())
                .address(user.getAddress())
                .hobby(user.getHobby())
                .intro(user.getIntro())
                .fansCount(user.getFansCount())
                .token(token)
                .createTime(user.getCreateTime())
                .disableEndTime(user.getDisableEndTime())
                .build();
    }


    private void validateLoginParams(UserLoginDTO dto) {
        if (!StringUtils.hasText(dto.getEmail())) {
            throw BusinessException.paramError("邮箱不能为空");
        }

        // 密码和验证码至少提供一个
        if (!StringUtils.hasText(dto.getPassword()) && !StringUtils.hasText(dto.getEmailCode())) {
            throw BusinessException.paramError("请提供密码或验证码");
        }
    }
    /**
     * 查询个人中心信息
     */
    @Override
    public UserInfoVO getCenterInfo(Long id) {
        log.info("查询个人中心信息，用户ID：{}", id);

        if (id == null || id <= 0) {
            throw BusinessException.paramError("用户ID不能为空");
        }

        User user = userMapper.getById(id);
        if (user == null) {
            throw BusinessException.userNotExist(MessageConstant.USER_NOT_EXIST);
        }

        // 生成新的token（可选，用于刷新token）
        String token = JwtUtil.generateToken(user.getId(), user.getEmail());

        return UserInfoVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .status(user.getStatus())
                .sex(user.getSex())
                .address(user.getAddress())
                .hobby(user.getHobby())
                .birthday(user.getBirthday())
                .intro(user.getIntro())
                .fansCount(user.getFansCount())
                .token(token)
                .createTime(user.getCreateTime())
                .build();
    }

    @Override
    public UserInfoVO getPublicProfile(Long currentUserId, Long targetUserId) {
        User user = userMapper.getById(targetUserId);
        if (user == null) {
            throw BusinessException.userNotExist("用户不存在");
        }
        boolean isSelf = currentUserId != null && currentUserId.equals(targetUserId);
        boolean visible = user.getProfileVisible() == null || user.getProfileVisible() == 1;
        if (!isSelf && !visible) {
            return UserInfoVO.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .avatar(user.getAvatar())
                    .build();
        }
        String token = JwtUtil.generateToken(user.getId(), user.getEmail());
        return UserInfoVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .status(user.getStatus())
                .sex(user.getSex())
                .address(user.getAddress())
                .birthday(user.getBirthday())
                .hobby(user.getHobby())
                .intro(user.getIntro())
                .fansCount(user.getFansCount())
                .token(token)
                .createTime(user.getCreateTime())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePrivacy(Long userId, Integer profileVisible) {
        if (userId == null) {
            throw BusinessException.paramError("用户ID不能为空");
        }
        User existUser = userMapper.getById(userId);
        if (existUser == null) {
            throw BusinessException.userNotExist("用户不存在");
        }
        User user = User.builder()
                .id(userId)
                .profileVisible(profileVisible == null ? 1 : profileVisible)
                .updateTime(LocalDateTime.now())
                .build();
        userMapper.update(user);
    }
    /**
     * 修改个人信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoVO updateCenterInfo(Long userId, UserInfoUpdateDTO userInfoUpdateDTO) {
        log.info("修改个人信息，用户ID：{}，修改内容：{}", userId, userInfoUpdateDTO);

        if (userId == null || userId <= 0) {
            throw BusinessException.paramError("用户ID不能为空");
        }

        User existUser = userMapper.getById(userId);
        if (existUser == null) {
            throw BusinessException.userNotExist("用户不存在");
        }

        // 检查用户名是否已被其他用户使用
        if (StringUtils.hasText(userInfoUpdateDTO.getUsername()) &&
                !userInfoUpdateDTO.getUsername().equals(existUser.getUsername())) {
            User userWithSameName = userMapper.getByUsername(userInfoUpdateDTO.getUsername());
            if (userWithSameName != null && !userWithSameName.getId().equals(userId)) {
                throw BusinessException.duplicateResource(MessageConstant.USERNAME_EXIST);
            }
        }

        // 打印接收到的生日值，用于调试
        log.info("接收到的生日值: {}", userInfoUpdateDTO.getBirthday());
        log.info("接收到的性别值: {}", userInfoUpdateDTO.getSex());

        // 构建更新后的用户对象
        User user = User.builder()
                .id(userId)
                .username(StringUtils.hasText(userInfoUpdateDTO.getUsername()) ?
                        userInfoUpdateDTO.getUsername() : existUser.getUsername())
                .avatar(StringUtils.hasText(userInfoUpdateDTO.getAvatar()) ?
                        userInfoUpdateDTO.getAvatar() : existUser.getAvatar())
                .address(StringUtils.hasText(userInfoUpdateDTO.getAddress()) ?
                        userInfoUpdateDTO.getAddress() : existUser.getAddress())
                .birthday(userInfoUpdateDTO.getBirthday() != null ?
                        userInfoUpdateDTO.getBirthday() : existUser.getBirthday())
                .sex(userInfoUpdateDTO.getSex() != null ?  // ✅ 修复：使用更新后的 sex
                        userInfoUpdateDTO.getSex() : existUser.getSex())
                .intro(StringUtils.hasText(userInfoUpdateDTO.getIntro()) ?
                        userInfoUpdateDTO.getIntro() : existUser.getIntro())
                .hobby(StringUtils.hasText(userInfoUpdateDTO.getHobby()) ?
                        userInfoUpdateDTO.getHobby() : existUser.getHobby())
                .email(existUser.getEmail())
                .password(existUser.getPassword())
                .status(existUser.getStatus())
                .createTime(existUser.getCreateTime())
                .updateTime(LocalDateTime.now())
                .build();

        log.info("准备更新的用户对象 - birthday: {}, sex: {}",
                user.getBirthday(), user.getSex());

        // 执行更新
        int updateCount = userMapper.update(user);
        log.info("更新影响行数: {}", updateCount);

        // 查询更新后的用户
        User updatedUser = userMapper.getById(userId);
        log.info("更新后查询 - birthday: {}, sex: {}",
                updatedUser.getBirthday(), updatedUser.getSex());

        // 生成新的token
        String token = JwtUtil.generateToken(updatedUser.getId(), updatedUser.getEmail());

        log.info("个人信息修改成功，用户ID：{}", userId);

        return UserInfoVO.builder()
                .id(updatedUser.getId())
                .username(updatedUser.getUsername())
                .email(updatedUser.getEmail())
                .avatar(updatedUser.getAvatar())
                .status(updatedUser.getStatus())
                .sex(updatedUser.getSex())
                .address(updatedUser.getAddress())
                .birthday(updatedUser.getBirthday())  // 这里会从数据库获取最新值
                .hobby(updatedUser.getHobby())
                .intro(updatedUser.getIntro())
                .fansCount(updatedUser.getFansCount())
                .token(token)
                .createTime(updatedUser.getCreateTime())
                .build();
    }

    /**
     * 发送修改密码验证码
     */
    @Override
    public void sendPwdCode(EmailCodeDTO emailCodeDTO) {
        String email = emailCodeDTO.getEmail();
        log.info("检查邮箱是否可修改密码：{}", email);

        if (email == null || email.trim().isEmpty()) {
            throw BusinessException.paramError("邮箱不能为空");
        }

        User user = userMapper.getByEmail(email);
        if (user == null) {
            throw BusinessException.userNotExist(MessageConstant.EMAIL_NOT_EXIST);
        }

        log.info("邮箱可修改密码：{}", email);
    }

    /**
     * 修改密码
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePassword(Long id, UserPasswordUpdateDTO userPasswordUpdateDTO) {
        log.info(String.format(MessageConstant.UPDATE_PASSWORD_LOG, userPasswordUpdateDTO.getEmail()));

        if (id == null || id <= 0) {
            throw BusinessException.paramError("用户ID不能为空");
        }

        String email = userPasswordUpdateDTO.getEmail();
        String newPassword = userPasswordUpdateDTO.getNewPassword();
        String emailCode = userPasswordUpdateDTO.getEmailCode();

        if (!StringUtils.hasText(email) || !StringUtils.hasText(newPassword) || !StringUtils.hasText(emailCode)) {
            throw BusinessException.paramError("密码修改信息不完整");
        }

        User user = userMapper.getById(id);
        if (user == null) {
            throw BusinessException.userNotExist(MessageConstant.USER_NOT_EXIST);
        }

        if (!email.equals(user.getEmail())) {
            throw BusinessException.paramError("邮箱与当前用户不匹配");
        }

        // 校验验证码
        String savedCode = redisTemplate.opsForValue().get(
                RedisConstant.CAPTCHA_PREFIX + email
        );
        if (savedCode == null || !savedCode.equals(emailCode)) {
            throw BusinessException.verifyCodeError(MessageConstant.VERIFICATION_CODE_ERROR);
        }

        // 加密新密码
        String encryptedPassword = DigestUtils.md5DigestAsHex(
                (SALT + newPassword).getBytes(StandardCharsets.UTF_8)
        );

        // 使用专门的更新密码方法
        int updateCount = userMapper.updatePassword(id, encryptedPassword, LocalDateTime.now());
        log.info("密码更新影响行数: {}", updateCount);

        if (updateCount != 1) {
            log.error("密码更新失败，影响行数: {}", updateCount);
            throw BusinessException.systemError("密码修改失败，请稍后重试");
        }

        // 修改成功后删除验证码
        redisTemplate.delete(RedisConstant.CAPTCHA_PREFIX + email);

        log.info("密码修改成功，用户ID：{}，新密码加密值：{}", id, encryptedPassword);
    }

    /**
     * 用户退出登录
     * 可选：将token加入黑名单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logout(Long userId, String token) {
        log.info("用户退出登录，用户ID：{}", userId);

        if (userId == null || userId <= 0) {
            throw BusinessException.paramError("用户ID不能为空");
        }

        // 将token加入黑名单，有效期7天（与token过期时间一致）
        String blacklistKey = "blacklist:token:" + token;
        redisTemplate.opsForValue().set(blacklistKey, "1", 7, TimeUnit.DAYS);

        log.info("用户退出登录成功，token已加入黑名单，用户ID：{}", userId);
    }
}
