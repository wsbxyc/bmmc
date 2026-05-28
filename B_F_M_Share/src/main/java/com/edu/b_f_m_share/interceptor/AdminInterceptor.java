package com.edu.b_f_m_share.interceptor;

import com.edu.b_f_m_share.constant.RedisConstant;
import com.edu.b_f_m_share.entity.User;
import com.edu.b_f_m_share.exception.BusinessException;
import com.edu.b_f_m_share.mapper.UserMapper;
import com.edu.b_f_m_share.vo.ResultVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.TimeUnit;

/**
 * 管理员权限拦截器
 * 核心逻辑：
 * 1. 拦截 /admin/** 接口
 * 2. 校验 Token 是否存在且有效
 * 3. 校验 Token 对应的用户是否为管理员 (user_type=1)
 */
@Slf4j
@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行 OPTIONS 请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 放行登录接口 (虽然拦截器配置通常会排除，但这里双重保险)
        String uri = request.getRequestURI();
        if (uri.contains("/admin/login")) {
            return true;
        }

        // 1. 获取 Token
        String token = request.getHeader("Admin-Token");
        if (!StringUtils.hasText(token)) {
            returnError(response, "未登录");
            return false;
        }

        // 2. 校验 Redis 中是否存在
        String key = RedisConstant.ADMIN_TOKEN_PREFIX + token;
        Object userIdObj = redisTemplate.opsForValue().get(key);

        if (userIdObj == null) {
            returnError(response, "登录已过期，请重新登录");
            return false;
        }

        Long userId = Long.valueOf(userIdObj.toString());

        // 3. 校验用户权限 (查库确保实时性)
        User user = userMapper.getById(userId);
        if (user == null) {
            returnError(response, "用户不存在");
            return false;
        }

        if (user.getUserType() != 1) { // 0=普通用户, 1=管理员
            returnError(response, "无管理员权限");
            return false;
        }

        // 4. Token 续期 (可选，这里简单处理不做自动续期，或者每次访问续期)
        redisTemplate.expire(key, RedisConstant.ADMIN_TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);

        // 将 userId 存入 request，方便 Controller 获取
        request.setAttribute("adminId", userId);

        return true;
    }

    private void returnError(HttpServletResponse response, String msg) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        ResultVO<Void> result = ResultVO.fail(msg);
        // 这里假设 ResultVO.fail 返回 code=0 或其他错误码
        // 如果 ResultVO 没有 code 字段，需根据实际情况调整
        // 通常 ResultVO 结构为 {code, msg, data}
        
        // 由于 ResultVO 可能没有 fail(msg) 方法，或者 code 定义不同
        // 这里手动构建 JSON 字符串以防万一，或者确保 ResultVO 可用
        // 假设 ResultVO 有标准结构
        String json = objectMapper.writeValueAsString(result);
        response.getWriter().write(json);
    }
}
