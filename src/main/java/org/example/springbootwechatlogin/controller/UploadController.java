package org.example.springbootwechatlogin.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 文件上传控制器
 * 负责处理文件上传相关的HTTP请求，主要用于用户头像的上传功能
 */
@RestController
@RequestMapping("/api/v1/upload")
@Tag(name = "文件上传接口", description = "处理用户头像等文件上传的相关操作")
public class UploadController {

    private static final Logger logger = LoggerFactory.getLogger(UploadController.class);
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;  // 5MB

    @Value("${file.upload-path:/tmp/uploads}")
    private String uploadPath;

    @Value("${file.access-url-prefix:/uploads/}")
    private String accessUrlPrefix;

    @Value("${server.base-url:http://localhost:8080}")
    private String serverBaseUrl;

    /**
     * 头像文件上传接口
     */
    @PostMapping("/avatar")
    @Operation(summary = "上传用户头像", description = "支持jpg、jpeg、png、gif、webp格式，最大5MB")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "上传成功",
                    content = @Content(schema = @Schema(implementation = UploadResponse.class))),
            @ApiResponse(responseCode = "400", description = "请求参数错误",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "服务器内部错误",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<?> uploadAvatar(
            @Parameter(description = "头像文件", required = true)
            @RequestParam("file") MultipartFile file) {
        Map<String, String> errorResponse = new HashMap<>();

        try {
            // 1. 验证文件
            if (!validateFile(file, errorResponse)) {
                return ResponseEntity.badRequest().body(errorResponse);
            }

            // 2. 准备上传目录
            Path uploadDirPath = prepareUploadDirectory();

            // 3. 生成文件名并保存
            String originalFilename = file.getOriginalFilename();
            String newFileName = generateFileName(originalFilename);
            Path destinationPath = uploadDirPath.resolve(newFileName);
            file.transferTo(destinationPath);

            // 4. 构建响应
            String fileUrl = serverBaseUrl + accessUrlPrefix + newFileName;
            UploadResponse response = new UploadResponse();
            response.setUrl(fileUrl);
            response.setFileName(newFileName);
            response.setFileSize(file.getSize());

            logger.info("头像上传成功，文件：{}，URL：{}", newFileName, fileUrl);
            return ResponseEntity.ok(response);

        } catch (IOException e) {
            logger.error("文件上传失败", e);
            errorResponse.put("message", "文件上传失败，请稍后重试");
            return ResponseEntity.status(500).body(errorResponse);
        } catch (Exception e) {
            logger.error("上传过程发生错误", e);
            errorResponse.put("message", "系统错误，请联系管理员");
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * 验证文件合法性
     */
    private boolean validateFile(MultipartFile file, Map<String, String> errorResponse) {
        // 检查文件是否为空
        if (file.isEmpty()) {
            errorResponse.put("message", "请选择要上传的文件");
            return false;
        }

        // 检查文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            errorResponse.put("message", "文件大小不能超过5MB");
            return false;
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            errorResponse.put("message", "只允许上传图片文件");
            return false;
        }

        // 检查文件扩展名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            errorResponse.put("message", "文件名无效");
            return false;
        }

        String safeName = originalFilename.replaceAll("[^a-zA-Z0-9_.-]", "");
        if (!safeName.contains(".")) {
            errorResponse.put("message", "文件缺少扩展名");
            return false;
        }

        String extension = safeName.substring(safeName.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            errorResponse.put("message", "不支持的文件格式，允许的格式：" + String.join(", ", ALLOWED_EXTENSIONS));
            return false;
        }

        return true;
    }

    /**
     * 准备上传目录（不存在则创建）
     */
    private Path prepareUploadDirectory() throws IOException {
        Path uploadDirPath = Paths.get(uploadPath);
        if (!Files.exists(uploadDirPath)) {
            Files.createDirectories(uploadDirPath);
            logger.info("创建上传目录：{}", uploadDirPath);
        }
        return uploadDirPath;
    }

    /**
     * 生成唯一文件名
     */
    private String generateFileName(String originalFilename) {
        String safeName = originalFilename.replaceAll("[^a-zA-Z0-9_.-]", "");
        String extension = "";
        if (safeName.contains(".")) {
            extension = safeName.substring(safeName.lastIndexOf("."));
        }
        return UUID.randomUUID().toString() + extension;
    }

    /**
     * 上传响应DTO
     */
    @lombok.Data
    @Schema(description = "文件上传成功响应")
    public static class UploadResponse {
        @Schema(description = "文件访问URL")
        private String url;

        @Schema(description = "服务器保存的文件名")
        private String fileName;

        @Schema(description = "文件大小（字节）")
        private long fileSize;
    }

    /**
     * 错误响应DTO
     */
    @lombok.Data
    @Schema(description = "错误响应")
    public static class ErrorResponse {
        @Schema(description = "错误信息")
        private String message;
    }
}