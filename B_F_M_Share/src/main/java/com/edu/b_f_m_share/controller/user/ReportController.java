package com.edu.b_f_m_share.controller.user;

import com.edu.b_f_m_share.dto.ReportDTO;
import com.edu.b_f_m_share.service.ReportService;
import com.edu.b_f_m_share.util.JwtUtil;
import com.edu.b_f_m_share.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 举报控制器
 */
@RestController
@RequestMapping("/user")
@Api(tags = "用户举报接口")
@Slf4j
public class ReportController {

    @Autowired
    private ReportService reportService;

    @PostMapping("/report")
    @ApiOperation("提交举报")
    public ResultVO<Void> report(@RequestBody @Valid ReportDTO reportDTO, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        reportService.createReport(userId, reportDTO);
        return ResultVO.success("举报成功");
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
}
