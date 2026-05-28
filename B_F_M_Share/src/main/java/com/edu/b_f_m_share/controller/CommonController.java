package com.edu.b_f_m_share.controller;

import com.edu.b_f_m_share.constant.FileUploadConstants;
import com.edu.b_f_m_share.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 通用接口控制器
 */
@RestController
@RequestMapping("/common")
@Api(tags = "通用接口")
@Slf4j
public class CommonController {

    @Value("${my.file.upload-path:D:/毕业论文/uploads/}")
    private String uploadPath;

    @Value("${server.port:8888}")
    private String port;

    /**
     * 文件上传
     */
    @PostMapping("/upload")
    @ApiOperation("文件上传")
    public ResultVO<String> upload(MultipartFile file, String type, HttpServletRequest request) {
        if (file == null || file.isEmpty()) {
            return ResultVO.fail("上传文件不能为空");
        }

        log.info("文件上传: {}, 类型: {}", file.getOriginalFilename(), type);

        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            originalFilename = "temp.jpg";
        }

        // 获取文件后缀
        String suffix = "";
        if (originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        } else {
            suffix = ".jpg"; // 默认后缀
        }

        // 生成新文件名
        String newFilename = UUID.randomUUID().toString() + suffix;

        // 根据类型确定上传路径 - 使用 FileUploadConstants 中定义的文件类型
        String targetDir = uploadPath; // 默认路径
        String urlPrefix = FileUploadConstants.UPLOAD_PATH_AVATAR; // 默认URL前缀

        if (type != null && !type.trim().isEmpty()) {
            // 使用 FileUploadConstants 中定义的存储路径常量
            switch (type) {
                case FileUploadConstants.TYPE_BOOKS:
                    targetDir = FileUploadConstants.getStoragePath(FileUploadConstants.UPLOAD_PATH_BOOKS);
                    urlPrefix = FileUploadConstants.UPLOAD_PATH_BOOKS;
                    break;
                case FileUploadConstants.TYPE_FILMS:
                    targetDir = FileUploadConstants.getStoragePath(FileUploadConstants.UPLOAD_PATH_FILMS);
                    urlPrefix = FileUploadConstants.UPLOAD_PATH_FILMS;
                    break;
                case FileUploadConstants.TYPE_MUSICS:
                    targetDir = FileUploadConstants.getStoragePath(FileUploadConstants.UPLOAD_PATH_MUSICS);
                    urlPrefix = FileUploadConstants.UPLOAD_PATH_MUSICS;
                    break;
                case FileUploadConstants.TYPE_MOMENTS:
                    targetDir = FileUploadConstants.getStoragePath(FileUploadConstants.UPLOAD_PATH_MOMENTS);
                    urlPrefix = FileUploadConstants.UPLOAD_PATH_MOMENTS;
                    break;
                case FileUploadConstants.TYPE_COMMENTS:
                    targetDir = FileUploadConstants.getStoragePath(FileUploadConstants.UPLOAD_PATH_COMMENTS);
                    urlPrefix = FileUploadConstants.UPLOAD_PATH_COMMENTS;
                    break;
                case FileUploadConstants.TYPE_CHAT:
                    targetDir = FileUploadConstants.getStoragePath(FileUploadConstants.UPLOAD_PATH_CHAT);
                    urlPrefix = FileUploadConstants.UPLOAD_PATH_CHAT;
                    break;
                case FileUploadConstants.TYPE_UPLOADS:
                    targetDir = FileUploadConstants.getStoragePath(FileUploadConstants.UPLOAD_PATH_UPLOADS);
                    urlPrefix = FileUploadConstants.UPLOAD_PATH_UPLOADS;
                    break;
                default:
                    // 其他类型使用默认路径
                    targetDir = FileUploadConstants.getStoragePath(FileUploadConstants.UPLOAD_PATH_UPLOADS);
                    urlPrefix = FileUploadConstants.UPLOAD_PATH_UPLOADS;
                    break;
            }
        }

        // 创建目录
        File dir = new File(targetDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            // 保存文件
            File dest = new File(dir, newFilename);
            file.transferTo(dest);

            // 验证文件是否保存成功
            if (!dest.exists()) {
                log.error("文件保存失败，文件不存在: {}", dest.getAbsolutePath());
                return ResultVO.fail("文件保存失败");
            }

            // 构造访问路径 - 使用相对路径，让前端自动拼接baseURL
            String fileUrl = urlPrefix + newFilename;

            log.info("文件上传成功，本地路径: {}, 访问路径: {}", dest.getAbsolutePath(), fileUrl);
            return ResultVO.success(fileUrl, "上传成功");
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return ResultVO.fail("文件上传失败: " + e.getMessage());
        }
    }
}