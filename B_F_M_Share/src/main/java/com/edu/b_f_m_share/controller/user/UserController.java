package com.edu.b_f_m_share.controller.user;

import com.edu.b_f_m_share.config.EmailConfig;
import com.edu.b_f_m_share.constant.MessageConstant;
import com.edu.b_f_m_share.constant.RedisConstant;
import com.edu.b_f_m_share.dto.*;
import com.edu.b_f_m_share.service.EmailService;
import com.edu.b_f_m_share.service.FollowService;
import com.edu.b_f_m_share.service.UserService;
import com.edu.b_f_m_share.util.JwtUtil;
import com.edu.b_f_m_share.vo.ResultVO;
import com.edu.b_f_m_share.vo.UserInfoVO;
import com.edu.b_f_m_share.dto.PrivacyUpdateDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

//用户控制类
@Slf4j
@RestController
@RequestMapping("/user")
@Api(tags = "C端用户接口")
public class UserController {
    @Autowired
    private EmailConfig emailConfig;
    @Autowired
    private UserService userService;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private JavaMailSender mailSender;
    @Autowired
    private EmailService emailService;
    @Autowired
    private FollowService followService;

    /**
     * 发送注册验证码
     */
    @PostMapping("/register/sendCode")
    @ApiOperation("发送注册邮箱验证码")
    public ResultVO sendRegisterCode(@RequestBody EmailCodeDTO emailCodeDTO) {
        String email = emailCodeDTO.getEmail();
        log.info("发送注册验证码，邮箱：{}", email);
        //校验邮箱格式
        if(!isValidEmail(emailCodeDTO.getEmail())){
            return ResultVO.fail(MessageConstant.EMAIL_FORMAT_ERROR);
        }
        //检查邮箱是否被注册
        userService.sendRegisterCode(emailCodeDTO);
        // 生成6位随机验证码
        String emailCode = String.format("%06d", (int) (Math.random() * 1000000));

        try {
            // 异步发送邮件 - 使用EmailService
            emailService.sendVerificationCodeAsync(email,  emailCode);
            // 存入Redis，有效期5分钟
            redisTemplate.opsForValue().set(
                    RedisConstant.CAPTCHA_PREFIX + email,
                    emailCode,
                    RedisConstant.CAPTCHA_EXPIRE_MINUTES,
                    TimeUnit.MINUTES
            );
            return ResultVO.success(MessageConstant.VERIFICATION_CODE_CONTENT);
        } catch (Exception e) {
            log.error("发送注册验证码失败: {}", e.getMessage());
            return ResultVO.fail(MessageConstant.CAPTCHA_SEND_FAIL);
        }
    }

    /**
     * 提交注册信息（含验证码验证）
     */
    @PostMapping("/register")
    @ApiOperation("用户注册提交")
    public ResultVO<UserInfoVO> register(@RequestBody UserRegisterDTO userRegisterDTO) {
        log.info(String.format(MessageConstant.USER_REGISTER_LOG,
                userRegisterDTO.getUsername(), userRegisterDTO.getEmail()));

        // 校验验证码
        String savedCode = redisTemplate.opsForValue().get(
                RedisConstant.CAPTCHA_PREFIX + userRegisterDTO.getEmail()
        );
        if (savedCode == null || !savedCode.equals(userRegisterDTO.getEmailCode())) {
            return ResultVO.fail(MessageConstant.VERIFICATION_CODE_ERROR);
        }

        // 调用service层注册
        UserInfoVO userInfoVO = userService.register(userRegisterDTO);

        // 注册成功后删除验证码
        redisTemplate.delete(RedisConstant.CAPTCHA_PREFIX + userRegisterDTO.getEmail());

        // 注册成功后自动登录，生成JWT返回
        String token = JwtUtil.generateToken(userInfoVO.getId(), userInfoVO.getEmail());
        userInfoVO.setToken(token);

        return ResultVO.success(userInfoVO, "注册成功，即将跳转首页");
    }
    /**
     * 用户登录
     */
    @PostMapping("/login")
    @ApiOperation("用户登录")
    public ResultVO<UserInfoVO> login(@RequestBody UserLoginDTO userLoginDTO) {
        log.info(String.format(MessageConstant.USER_LOGIN_LOG, userLoginDTO.getEmail()));

        // 调用service层登录
        UserInfoVO userInfoVO = userService.login(userLoginDTO);

        // 生成JWT令牌
        String token = JwtUtil.generateToken(userInfoVO.getId(), userInfoVO.getEmail());
        userInfoVO.setToken(token);

        return ResultVO.success(userInfoVO, "登录成功");
    }

    /**
     * 查询个人中心信息
     */
    @GetMapping("/center/info")
    @ApiOperation("查询个人中心信息")
    public ResultVO<UserInfoVO> getCenterInfo(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return ResultVO.fail("请先登录");
        }
        log.info("查询个人中心信息，用户ID：{}", userId);

        UserInfoVO userInfoVO = userService.getCenterInfo(userId);
        return ResultVO.success(userInfoVO);
    }
    /**
     * 修改个人信息
     */
    @PutMapping("/center/info")
    @ApiOperation("修改个人信息")
    public ResultVO<UserInfoVO> updateCenterInfo(@Valid @RequestBody UserInfoUpdateDTO userInfoUpdateDTO,
                                                 HttpServletRequest request) {
        // 从token获取当前用户ID
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return ResultVO.fail("请先登录");
        }
        log.info("修改个人信息，用户ID：{}", userId);

        UserInfoVO userInfoVO = userService.updateCenterInfo(userId, userInfoUpdateDTO);
        return ResultVO.success(userInfoVO, "个人信息修改成功");
    }

    @PutMapping("/center/privacy")
    @ApiOperation("修改个人信息可见性")
    public ResultVO<Void> updatePrivacy(@RequestBody PrivacyUpdateDTO dto, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return ResultVO.fail("请先登录");
        }
        userService.updatePrivacy(userId, dto.getProfileVisible());
        return ResultVO.success("隐私设置已更新");
    }

    @GetMapping("/profile/{targetUserId}")
    @ApiOperation("查看用户公开信息")
    public ResultVO<UserInfoVO> getPublicProfile(@PathVariable Long targetUserId, HttpServletRequest request) {
        Long currentUserId = null;
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                currentUserId = JwtUtil.parseUserId(token);
            }
        } catch (Exception ignored) {}
        UserInfoVO vo = userService.getPublicProfile(currentUserId, targetUserId);
        return ResultVO.success(vo);
    }
    /**
     * 发送修改密码验证码
     */
    @PostMapping("/center/sendPwdCode")
    @ApiOperation("发送修改密码验证码")
    public ResultVO<Void> sendPwdCode(@Valid @RequestBody EmailCodeDTO emailCodeDTO, HttpServletRequest request) {
        log.info("发送修改密码验证码，邮箱：{}", emailCodeDTO.getEmail());

        // 校验邮箱格式
        if (!isValidEmail(emailCodeDTO.getEmail())) {
            return ResultVO.fail(MessageConstant.EMAIL_FORMAT_ERROR);
        }

        // 从token获取当前用户ID，验证该邮箱是否属于当前用户
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return ResultVO.fail("请先登录");
        }

        // 调用service层业务校验
        userService.sendPwdCode(emailCodeDTO);

        // 生成6位随机验证码
        String captcha = generateCaptcha();

        try {
            // 异步发送邮件 - 使用EmailService
            emailService.sendVerificationCodeAsync(emailCodeDTO.getEmail(), captcha);

            // 存入Redis，有效期5分钟
            redisTemplate.opsForValue().set(
                    RedisConstant.CAPTCHA_PREFIX + emailCodeDTO.getEmail(),
                    captcha,
                    RedisConstant.CAPTCHA_EXPIRE_MINUTES,
                    TimeUnit.MINUTES
            );

            return ResultVO.success("验证码发送成功，请查收邮箱");
        } catch (Exception e) {
            log.error("发送修改密码验证码失败: {}", e.getMessage());
            return ResultVO.fail(MessageConstant.CAPTCHA_SEND_FAIL);
        }
    }
    /**
     * 修改密码
     */
    @PutMapping("/center/updatePwd")
    @ApiOperation("修改密码")
    public ResultVO<Void> updatePassword(@Valid @RequestBody UserPasswordUpdateDTO userPasswordUpdateDTO,
                                         HttpServletRequest request) {
        // 从token获取当前用户ID
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return ResultVO.fail("请先登录");
        }
        log.info(String.format(MessageConstant.UPDATE_PASSWORD_LOG, userPasswordUpdateDTO.getEmail()));

        // 校验验证码
        String savedCode = redisTemplate.opsForValue().get(
                RedisConstant.CAPTCHA_PREFIX + userPasswordUpdateDTO.getEmail()
        );
        if (savedCode == null || !savedCode.equals(userPasswordUpdateDTO.getEmailCode())) {
            return ResultVO.fail(MessageConstant.VERIFICATION_CODE_ERROR);
        }

        // 调用service层修改密码
        userService.updatePassword(userId, userPasswordUpdateDTO);

        // 修改成功后删除验证码
        redisTemplate.delete(RedisConstant.CAPTCHA_PREFIX + userPasswordUpdateDTO.getEmail());

        return ResultVO.success("密码修改成功，请重新登录");
    }
    /**
     * 退出登录
     */
    /**
     * 退出登录
     */
    @PostMapping("/logout")
    @ApiOperation("退出登录")
    public ResultVO<Void> logout(HttpServletRequest request) {
        log.info(MessageConstant.USER_LOGOUT_LOG);

        // 从token获取当前用户ID
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return ResultVO.success("已退出登录");
        }
        
        String token = request.getHeader("Authorization").substring(7);

        // 调用service层退出登录，将token加入黑名单
        userService.logout(userId, token);

        return ResultVO.success("退出登录成功");
    }
    /**
     * 刷新token
     */
    @PostMapping("/refresh/token")
    @ApiOperation("刷新token")
    public ResultVO<String> refreshToken(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return ResultVO.fail("请先登录");
        }
        log.info("刷新token，用户ID：{}", userId);

        // 获取用户信息
        UserInfoVO userInfoVO = userService.getCenterInfo(userId);
        
        // 生成新token
        String newToken = JwtUtil.generateToken(userInfoVO.getId(), userInfoVO.getEmail());
        return ResultVO.success(newToken);
    }

    // ============== 关注相关接口 ==============
    @PostMapping("/follow/{targetUserId}")
    @ApiOperation("关注用户")
    public ResultVO<Void> follow(@PathVariable Long targetUserId, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        followService.follow(userId, targetUserId);
        return ResultVO.success("关注成功");
    }

    @DeleteMapping("/follow/{targetUserId}")
    @ApiOperation("取消关注")
    public ResultVO<Void> unfollow(@PathVariable Long targetUserId, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        followService.unfollow(userId, targetUserId);
        return ResultVO.success("已取消关注");
    }

    @GetMapping("/follow/status/{targetUserId}")
    @ApiOperation("查询是否已关注")
    public ResultVO<Boolean> followStatus(@PathVariable Long targetUserId, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        boolean following = followService.isFollowing(userId, targetUserId);
        return ResultVO.success(following);
    }

    @GetMapping("/fans/count/{userId}")
    @ApiOperation("获取用户粉丝数")
    public ResultVO<Long> fansCount(@PathVariable Long userId) {
        Long count = followService.getFansCount(userId);
        return ResultVO.success(count);
    }

    /**
     * 从请求中获取当前用户ID（安全版本，token无效时返回null）
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            return null;
        }
        token = token.substring(7);
        return JwtUtil.parseUserIdSafely(token);
    }
    /**
     * 生成6位随机验证码
     */
    private String generateCaptcha() {
        return String.format("%06d", (int) (Math.random() * 1000000));
    }

    /**
     * 校验邮箱格式
     */
    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return Pattern.matches(emailRegex, email);
    }



}
