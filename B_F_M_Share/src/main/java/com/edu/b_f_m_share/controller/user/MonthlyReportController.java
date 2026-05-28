package com.edu.b_f_m_share.controller.user;

import com.edu.b_f_m_share.constant.ReportConstants;
import com.edu.b_f_m_share.dto.MonthlyReportGenerateDTO;
import com.edu.b_f_m_share.dto.MonthlyReportQueryDTO;
import com.edu.b_f_m_share.service.MonthlyReportService;
import com.edu.b_f_m_share.util.JwtUtil;
import com.edu.b_f_m_share.vo.MonthlyReportListVO;
import com.edu.b_f_m_share.vo.MonthlyReportVO;
import com.edu.b_f_m_share.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 月度报告控制器
 * 对应需求：018（月度报告模块）
 */
@Slf4j
@RestController
@RequestMapping("/report")
@Api(tags = "月度报告接口")
public class MonthlyReportController {

    @Autowired
    private MonthlyReportService reportService;

    /**
     * 生成月度报告
     */
    @PostMapping("/generate")
    @ApiOperation("生成月度报告")
    public ResultVO<MonthlyReportVO> generateReport(
            @Valid @RequestBody MonthlyReportGenerateDTO generateDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(ReportConstants.LOG_GENERATE_REPORT, userId, generateDTO.getYear(), generateDTO.getMonth());

        MonthlyReportVO reportVO = reportService.generateReport(userId, generateDTO);
        return ResultVO.success(reportVO, ReportConstants.MSG_GENERATE_SUCCESS);
    }

    /**
     * 获取月度报告详情
     */
    @GetMapping("/{reportId}")
    @ApiOperation("获取月度报告详情")
    public ResultVO<MonthlyReportVO> getReport(
            @ApiParam(value = "报告ID", required = true)
            @PathVariable Long reportId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(ReportConstants.LOG_GET_REPORT, userId, reportId);

        MonthlyReportVO reportVO = reportService.getReport(userId, reportId);
        return ResultVO.success(reportVO);
    }

    /**
     * 获取月度报告列表
     */
    @GetMapping("/list")
    @ApiOperation("获取月度报告列表")
    public ResultVO<Map<String, Object>> getReportList(
            @Valid MonthlyReportQueryDTO queryDTO,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(ReportConstants.LOG_GET_REPORT_LIST, userId, queryDTO.getYear(), queryDTO.getMonth());

        List<MonthlyReportListVO> list = reportService.getReportList(userId, queryDTO);
        Long total = reportService.getReportTotal(userId, queryDTO);

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", list);
        pageResult.put("total", total);
        pageResult.put("pageNum", queryDTO.getPageNum());
        pageResult.put("pageSize", queryDTO.getPageSize());
        pageResult.put("pages", (int) Math.ceil((double) total / queryDTO.getPageSize()));

        return ResultVO.success(pageResult);
    }

    /**
     * 删除月度报告
     */
    @DeleteMapping("/{reportId}")
    @ApiOperation("删除月度报告")
    public ResultVO<Void> deleteReport(
            @ApiParam(value = "报告ID", required = true)
            @PathVariable Long reportId,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(ReportConstants.LOG_DELETE_REPORT, userId, reportId);

        reportService.deleteReport(userId, reportId);
        return ResultVO.success(ReportConstants.MSG_DELETE_SUCCESS);
    }

    /**
     * 获取最新月度报告
     */
    @GetMapping("/latest")
    @ApiOperation("获取最新月度报告")
    public ResultVO<MonthlyReportVO> getLatestReport(HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(ReportConstants.LOG_GET_LATEST_REPORT, userId);

        MonthlyReportVO reportVO = reportService.getLatestReport(userId);
        return ResultVO.success(reportVO);
    }

    /**
     * 检查报告是否存在
     */
    @GetMapping("/check")
    @ApiOperation("检查报告是否存在")
    public ResultVO<Map<String, Object>> checkReportExists(
            @ApiParam(value = "年份", required = true)
            @RequestParam Integer year,
            @ApiParam(value = "月份", required = true)
            @RequestParam Integer month,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);

        Boolean exists = reportService.checkReportExists(userId, year, month);

        Map<String, Object> result = new HashMap<>();
        result.put("exists", exists);
        result.put("year", year);
        result.put("month", month);

        return ResultVO.success(result);
    }

    /**
     * 获取报告统计数据
     */
    @GetMapping("/stats")
    @ApiOperation("获取报告统计数据")
    public ResultVO<Map<String, Object>> getReportStats(
            @ApiParam(value = "年份")
            @RequestParam(required = false) Integer year,
            HttpServletRequest request) {

        Long userId = getCurrentUserId(request);
        log.info(ReportConstants.LOG_GET_REPORT_STATS, userId, year);

        Map<String, Object> stats = reportService.getReportStats(userId, year);
        return ResultVO.success(stats);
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