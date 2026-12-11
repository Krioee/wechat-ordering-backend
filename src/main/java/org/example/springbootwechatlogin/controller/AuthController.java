package org.example.springbootwechatlogin.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.springbootwechatlogin.service.WeChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 *
 * <p>该控制器负责处理用户认证相关的HTTP请求，是微信小程序登录功能的入口点。
 * 它提供了完整的认证API，包括登录和令牌验证功能。</p>
 *
 * <p>主要功能：</p>
 * <ul>
 *   <li>处理微信小程序登录请求</li>
 *   <li>验证JWT令牌的有效性</li>
 *   <li>统一的错误处理和响应格式</li>
 * </ul>
 *
 * <p>API路径前缀：/api/v1/auth</p>
 *
 * <p>响应格式：</p>
 * <ul>
 *   <li>成功响应：HTTP 200 + JSON数据</li>
 *   <li>客户端错误：HTTP 400 + 错误信息</li>
 *   <li>服务器错误：HTTP 500 + 错误信息</li>
 * </ul>
 *
 * <p>安全策略：</p>
 * <ul>
 *   <li>登录接口不需要认证</li>
 *   <li>其他接口需要有效的JWT令牌</li>
 *   <li>所有输入参数都会进行验证</li>
 * </ul>
 *
 * @author SpringBootWechatLogin
 * @version 1.0.0
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "认证管理", description = "微信小程序登录及令牌验证相关接口")
public class AuthController {

    @Autowired
    private WeChatService weChatService;

    /**
     * 微信小程序登录请求参数
     * 用于Swagger文档中请求体的Schema定义
     */
    @Schema(name = "LoginRequest", description = "微信登录请求参数")
    public static class LoginRequest {
        @Schema(description = "微信临时登录凭证code", required = true, example = "071abc123def456")
        private String code;

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }
    }

    /**
     * 微信小程序登录接口
     *
     * <p>这是微信小程序用户登录的核心API接口。前端通过wx.login()获取临时code后，
     * 调用此接口完成用户登录，获取访问令牌和用户信息。</p>
     *
     * <p>请求流程：</p>
     * <ol>
     *   <li>小程序调用wx.login()获取临时code</li>
     *   <li>前端将code发送到此接口</li>
     *   <li>后端使用code向微信服务器换取OpenID</li>
     *   <li>根据OpenID查找或创建用户</li>
     *   <li>生成JWT令牌并返回用户信息</li>
     * </ol>
     */
    @PostMapping("/login")
    @Operation(
            summary = "微信小程序登录",
            description = "通过微信临时code获取登录令牌和用户信息",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "登录请求参数（包含微信code）",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = LoginRequest.class),
                            examples = @ExampleObject(
                                    value = "{\n  \"code\": \"071abc123def456\"\n}"
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "登录成功",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "{\n  \"token\": \"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...\",\n  \"userInfo\": {\n    \"id\": 1,\n    \"openid\": \"wx_openid_123\",\n    \"nickname\": \"微信用户_abcd1234\",\n    \"avatarUrl\": \"https://...\",\n    \"createdAt\": \"2024-01-01T12:00:00\"\n  }\n}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "参数错误",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "{\n  \"message\": \"参数错误：code不能为空\"\n}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "服务器错误",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "{\n  \"message\": \"登录失败: 微信服务器异常\"\n}"
                            )
                    )
            )
    })
    public ResponseEntity<?> wechatLogin(@RequestBody LoginRequest payload) {
        try {
            // 从请求体中获取并验证code参数
            String code = payload.getCode();
            if (code == null || code.trim().isEmpty()) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "参数错误：code不能为空");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            // 调用微信登录服务处理登录逻辑
            Map<String, Object> result = weChatService.login(code);

            // 返回成功响应
            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            // 参数验证错误
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "参数错误: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);

        } catch (Exception e) {
            // 其他服务器内部错误
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "登录失败: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * JWT令牌验证接口
     *
     * <p>该接口用于验证客户端提供的JWT令牌是否有效。这是一个受保护的接口，
     * 只有携带有效JWT令牌的请求才能成功访问。</p>
     */
    @GetMapping("/check")
    @Operation(
            summary = "验证JWT令牌有效性",
            description = "检查当前请求头中的Bearer令牌是否有效（需携带令牌访问）",
            security = @SecurityRequirement(name = "bearerAuth"), // 声明需要Bearer认证
            parameters = @Parameter(
                    name = "Authorization",
                    description = "Bearer令牌，格式：Bearer {token}",
                    in = ParameterIn.HEADER,
                    required = true,
                    example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "令牌有效",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "{\n  \"message\": \"Token is valid\"\n}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "未授权（令牌无效或已过期）",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "{\n  \"message\": \"未授权：Token无效或已过期\"\n}"
                            )
                    )
            )
    })
    public ResponseEntity<?> checkToken() {
        // 如果能执行到这里，说明JWT令牌已通过拦截器验证
        Map<String, String> response = new HashMap<>();
        response.put("message", "Token is valid");
        return ResponseEntity.ok(response);
    }
}