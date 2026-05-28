package com.edu.b_f_m_share.controller.admin;

import com.edu.b_f_m_share.dto.AdminLoginDTO;
import com.edu.b_f_m_share.dto.PageQueryDTO;
import com.edu.b_f_m_share.service.AdminService;
import com.edu.b_f_m_share.vo.AdminVO;
import com.edu.b_f_m_share.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

/**
 * 管理员控制器
 */
@RestController
@RequestMapping("/admin")
@Api(tags = "管理员接口")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @PostMapping("/login")
    @ApiOperation("管理员登录")
    public ResultVO<AdminVO> login(@RequestBody @Valid AdminLoginDTO loginDTO) {
        AdminVO adminVO = adminService.login(loginDTO);
        return ResultVO.success(adminVO);
    }

    @PostMapping("/logout")
    @ApiOperation("退出登录")
    public ResultVO<Void> logout(HttpServletRequest request) {
        String token = request.getHeader("Admin-Token");
        adminService.logout(token);
        return ResultVO.success("退出成功");
    }

    @GetMapping("/stats")
    @ApiOperation("首页统计")
    public ResultVO<Map<String, Object>> getHomeStats() {
        return ResultVO.success(adminService.getHomeStats());
    }

    // ============ 用户管理 ============
    @GetMapping("/users")
    @ApiOperation("用户列表")
    public ResultVO<Map<String, Object>> getUserList(
            PageQueryDTO pageQueryDTO,
            @RequestParam(required = false) String keyword) {
        return ResultVO.success(adminService.getUserList(pageQueryDTO, keyword));
    }

    @PutMapping("/user/ban")
    @ApiOperation("禁用/解禁用户")
    public ResultVO<Void> banUser(
            @RequestParam Long userId,
            @RequestParam Integer type) { // 1=禁用, 0=解禁
        adminService.banUser(userId, type);
        return ResultVO.success(type == 1 ? "禁用成功" : "解禁成功");
    }

    // ============ 动态管理 ============
    @GetMapping("/moments")
    @ApiOperation("动态列表")
    public ResultVO<Map<String, Object>> getMomentList(
            PageQueryDTO pageQueryDTO,
            @RequestParam(required = false) String keyword) {
        return ResultVO.success(adminService.getMomentList(pageQueryDTO, keyword));
    }

    @DeleteMapping("/moment/{id}")
    @ApiOperation("删除动态")
    public ResultVO<Void> deleteMoment(@PathVariable Long id) {
        adminService.deleteMoment(id);
        return ResultVO.success("删除成功");
    }

    // ============ 举报管理 ============
    @GetMapping("/reports")
    @ApiOperation("举报列表")
    public ResultVO<Map<String, Object>> getReportList(
            PageQueryDTO pageQueryDTO,
            @RequestParam(required = false) Integer status) {
        return ResultVO.success(adminService.getReportList(pageQueryDTO, status));
    }

    @PutMapping("/report/audit")
    @ApiOperation("审核举报")
    public ResultVO<Void> auditReport(
            @RequestParam Long reportId,
            @RequestParam Integer status, // 1=违规(删除), 2=驳回
            HttpServletRequest request) {
        Long adminId = (Long) request.getAttribute("adminId");
        adminService.auditReport(reportId, status, adminId);
        return ResultVO.success("审核完成");
    }

    // ============ 审核管理 ============
    @GetMapping("/audits")
    @ApiOperation("获取待审核列表")
    public ResultVO<Map<String, Object>> getAuditList(
            PageQueryDTO pageQueryDTO,
            @RequestParam(defaultValue = "0") Integer type // 0=动态, 1=评论
    ) {
        return ResultVO.success(adminService.getAuditList(pageQueryDTO, type));
    }

    @PutMapping("/audit")
    @ApiOperation("审核内容")
    public ResultVO<Void> auditContent(
            @RequestParam Long id,
            @RequestParam Integer type, // 0=动态, 1=评论
            @RequestParam Integer status // 1=通过, 2=驳回
    ) {
        adminService.auditContent(id, type, status);
        return ResultVO.success("操作成功");
    }

    @PutMapping("/audit/batch")
    @ApiOperation("批量审核内容")
    public ResultVO<Void> auditContentBatch(
            @RequestBody Map<String, Object> params
    ) {
        // params: ids(List<Long>), type(Integer), status(Integer)
        adminService.auditContentBatch(params);
        return ResultVO.success("批量操作成功");
    }

    // ============ 图书管理 ============
    @Autowired
    private com.edu.b_f_m_share.service.BookService bookService;

    @GetMapping("/books")
    @ApiOperation("图书列表")
    public ResultVO<Map<String, Object>> getBookList(PageQueryDTO pageQueryDTO) {
        return ResultVO.success(bookService.getBookListAdmin(pageQueryDTO));
    }

    @PostMapping("/book")
    @ApiOperation("新增图书")
    public ResultVO<Void> saveBook(@RequestBody com.edu.b_f_m_share.vo.BookVO bookVO) {
        bookService.saveBook(bookVO);
        return ResultVO.success("新增成功");
    }

    @PutMapping("/book")
    @ApiOperation("更新图书")
    public ResultVO<Void> updateBook(@RequestBody com.edu.b_f_m_share.vo.BookVO bookVO) {
        bookService.updateBook(bookVO);
        return ResultVO.success("更新成功");
    }

    @DeleteMapping("/book/{id}")
    @ApiOperation("删除图书")
    public ResultVO<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResultVO.success("删除成功");
    }

    // ============ 电影管理 ============
    @Autowired
    private com.edu.b_f_m_share.service.FilmService filmService;

    @GetMapping("/films")
    @ApiOperation("电影列表")
    public ResultVO<Map<String, Object>> getFilmList(PageQueryDTO pageQueryDTO) {
        return ResultVO.success(filmService.getFilmListAdmin(pageQueryDTO));
    }

    @PostMapping("/film")
    @ApiOperation("新增电影")
    public ResultVO<Void> saveFilm(@RequestBody com.edu.b_f_m_share.vo.FilmVO filmVO) {
        filmService.saveFilm(filmVO);
        return ResultVO.success("新增成功");
    }

    @PutMapping("/film")
    @ApiOperation("更新电影")
    public ResultVO<Void> updateFilm(@RequestBody com.edu.b_f_m_share.vo.FilmVO filmVO) {
        filmService.updateFilm(filmVO);
        return ResultVO.success("更新成功");
    }

    @DeleteMapping("/film/{id}")
    @ApiOperation("删除电影")
    public ResultVO<Void> deleteFilm(@PathVariable Long id) {
        filmService.deleteFilm(id);
        return ResultVO.success("删除成功");
    }

    // ============ 音乐管理 ============
    @Autowired
    private com.edu.b_f_m_share.service.MusicService musicService;

    @GetMapping("/musics")
    @ApiOperation("音乐列表")
    public ResultVO<Map<String, Object>> getMusicList(PageQueryDTO pageQueryDTO) {
        return ResultVO.success(musicService.getMusicListAdmin(pageQueryDTO));
    }

    @PostMapping("/music")
    @ApiOperation("新增音乐")
    public ResultVO<Void> saveMusic(@RequestBody com.edu.b_f_m_share.vo.MusicVO musicVO) {
        musicService.saveMusic(musicVO);
        return ResultVO.success("新增成功");
    }

    @PutMapping("/music")
    @ApiOperation("更新音乐")
    public ResultVO<Void> updateMusic(@RequestBody com.edu.b_f_m_share.vo.MusicVO musicVO) {
        musicService.updateMusic(musicVO);
        return ResultVO.success("更新成功");
    }

    @DeleteMapping("/music/{id}")
    @ApiOperation("删除音乐")
    public ResultVO<Void> deleteMusic(@PathVariable Long id) {
        musicService.deleteMusic(id);
        return ResultVO.success("删除成功");
    }

    // ============ 月度报告管理 ============
    @Autowired
    private com.edu.b_f_m_share.service.MonthlyReportService reportService;

    @GetMapping("/monthly-reports")
    @ApiOperation("月度报告列表")
    public ResultVO<Map<String, Object>> getMonthlyReportList(PageQueryDTO pageQueryDTO) {
        return ResultVO.success(reportService.getReportListAdmin(pageQueryDTO));
    }

    @DeleteMapping("/monthly-report/{id}")
    @ApiOperation("删除月度报告")
    public ResultVO<Void> deleteMonthlyReport(@PathVariable Long id) {
        reportService.deleteReportAdmin(id);
        return ResultVO.success("删除成功");
    }
}
