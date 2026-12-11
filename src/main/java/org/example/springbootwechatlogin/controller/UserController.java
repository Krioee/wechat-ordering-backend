package org.example.springbootwechatlogin.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.springbootwechatlogin.entity.User;
import org.example.springbootwechatlogin.service.UserService;
import org.example.springbootwechatlogin.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/user")
@Tag(name = "用户信息管理", description = "用户个人信息查询与更新接口")
@SecurityRequirement(name = "bearerAuth") // 声明需要JWT认证
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    @Operation(
            summary = "获取当前登录用户信息",
            description = "通过请求头中的JWT令牌解析用户openid，查询并返回用户详细信息",
            parameters = {
                    @Parameter(
                            name = "Authorization",
                            in = ParameterIn.HEADER,
                            required = true,
                            description = "JWT认证令牌，格式为：Bearer {token}",
                            schema = @Schema(type = "string", example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
                    )
            }
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "获取用户信息成功",
                    content = @Content(schema = @Schema(implementation = User.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "未授权（令牌无效或未包含openid）",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "用户不存在",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "系统异常",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<?> getProfile(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").replace("Bearer ", "");
            String openid = jwtUtil.getOpenidFromToken(token);
            if (openid == null) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "未授权：Token中未包含OpenID");
                return ResponseEntity.status(401).body(error);
            }

            User user = userService.getByOpenidForUpdate(openid);
            return ResponseEntity.ok(user);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "获取用户信息失败: " + e.getMessage());
            return ResponseEntity.status(404).body(error);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "系统异常: " + e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * 更新当前用户信息
     */
    @PutMapping("/profile")
    @Operation(
            summary = "更新当前登录用户信息",
            description = "通过请求头中的JWT令牌解析用户身份，更新用户昵称或头像信息（至少提供一项）",
            parameters = {
                    @Parameter(
                            name = "Authorization",
                            in = ParameterIn.HEADER,
                            required = true,
                            description = "JWT认证令牌，格式为：Bearer {token}",
                            schema = @Schema(type = "string", example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
                    )
            },
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "用户信息更新请求体",
                    required = true,
                    content = @Content(
                            schema = @Schema(
                                    implementation = UpdateUserRequest.class
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "用户信息更新成功",
                    content = @Content(schema = @Schema(implementation = User.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "参数错误（未提供有效更新字段）",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "未授权（令牌无效或未包含openid）",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "用户不存在",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "系统异常",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<?> updateProfile(
            @RequestBody Map<String, String> payload,
            HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").replace("Bearer ", "");
            String openid = jwtUtil.getOpenidFromToken(token);
            if (openid == null) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "未授权：Token中未包含OpenID");
                return ResponseEntity.status(401).body(error);
            }

            User currentUser = userService.getByOpenidForUpdate(openid);
            Long userId = currentUser.getId();

            String nickname = payload.get("nickname");
            String avatarUrl = payload.get("avatarUrl");
            if ((nickname == null || nickname.trim().isEmpty()) &&
                    (avatarUrl == null || avatarUrl.trim().isEmpty())) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "参数错误：至少需要提供昵称或头像URL中的一个");
                return ResponseEntity.badRequest().body(error);
            }

            User updatedUser = userService.updateUserProfile(userId, nickname, avatarUrl);
            return ResponseEntity.ok(updatedUser);

        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "参数错误: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "更新失败: " + e.getMessage());
            return ResponseEntity.status(404).body(error);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "系统异常: " + e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * 用户信息更新请求DTO
     */
    @Schema(description = "用户信息更新请求参数")
    public static class UpdateUserRequest {
        @Schema(description = "用户昵称", example = "张三")
        private String nickname;

        @Schema(description = "用户头像URL", example = "https://example.com/avatar.jpg")
        private String avatarUrl;

        // getter和setter方法
        public String getNickname() {
            return nickname;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public String getAvatarUrl() {
            return avatarUrl;
        }

        public void setAvatarUrl(String avatarUrl) {
            this.avatarUrl = avatarUrl;
        }
    }

    /**
     * 错误响应DTO
     */
    @Schema(description = "错误响应信息")
    public static class ErrorResponse {
        @Schema(description = "错误提示消息", example = "获取用户信息失败：用户不存在")
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}