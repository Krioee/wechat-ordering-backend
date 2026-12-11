package org.example.springbootwechatlogin.service;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.springbootwechatlogin.entity.User;
import org.example.springbootwechatlogin.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 微信服务类
 *
 * <p>该服务类专门负责与微信官方API进行交互，是微信小程序登录功能的核心组件。
 * 它封装了微信登录的完整流程，包括与微信服务器的通信、用户信息处理和JWT令牌生成。</p>
 *
 * <p>主要功能包括：</p>
 * <ul>
 *   <li>调用微信jscode2session接口获取用户OpenID</li>
 *   <li>处理微信API的响应和错误</li>
 *   <li>协调用户服务完成用户注册/登录</li>
 *   <li>生成JWT令牌供客户端使用</li>
 * </ul>
 *
 * <p>微信登录流程：</p>
 * <ol>
 *   <li>小程序端调用wx.login()获取临时code</li>
 *   <li>前端将code发送到后端</li>
 *   <li>后端使用code调用微信API换取OpenID</li>
 *   <li>根据OpenID查找或创建用户</li>
 *   <li>生成JWT令牌返回给前端</li>
 * </ol>
 *
 * <p>安全注意事项：</p>
 * <ul>
 *   <li>AppSecret应该安全存储，不能泄露给客户端</li>
 *   <li>临时code只能使用一次，且有5分钟有效期</li>
 *   <li>应该验证微信API返回的错误码</li>
 * </ul>
 *
 * @author SpringBootWechatLogin
 * @version 1.0.0
 * @since 2024-01-01
 * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/login/auth.code2Session.html">微信登录API文档</a>
 */
@Service
@Tag(name = "微信服务", description = "处理微信小程序登录相关逻辑，包括与微信API交互、用户认证和令牌生成")
public class WeChatService {

    @Value("${wx.appid}")
    private String appid;

    @Value("${wx.secret}")
    private String secret;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 微信小程序登录核心方法
     *
     * <p>这是微信小程序登录流程的核心方法，负责完成从临时code到用户登录的完整流程。
     * 该方法整合了微信API调用、用户管理和JWT令牌生成等多个步骤。</p>
     *
     * <p>处理流程：</p>
     * <ol>
     *   <li>调用微信API，使用临时code换取用户OpenID</li>
     *   <li>根据OpenID查找现有用户，如不存在则自动创建</li>
     *   <li>为用户生成JWT访问令牌</li>
     *   <li>返回包含令牌和用户信息的完整响应</li>
     * </ol>
     *
     * <p>返回数据结构：</p>
     * <pre>
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     *   "userInfo": {
     *     "id": 1,
     *     "openid": "wx_openid_123",
     *     "nickname": "微信用户_abcd1234",
     *     "avatarUrl": "https://...",
     *     "createdAt": "2024-01-01T12:00:00"
     *   }
     * }
     * </pre>
     *
     * @param code 小程序前端通过wx.login()获取的临时登录凭证，有效期5分钟，只能使用一次
     * @return 包含JWT令牌和用户信息的Map对象
     * @throws IllegalArgumentException 如果code为null或空字符串
     * @throws RuntimeException 如果微信API调用失败或其他处理异常
     */
    @Operation(summary = "微信小程序登录", description = "通过微信临时登录凭证code完成用户登录，返回JWT令牌和用户信息")
    @Parameter(name = "code", description = "微信小程序wx.login()获取的临时code", required = true, example = "011aBcD2EfGhIjKlMnOpQrStUvWxYz")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "登录成功",
                    content = @Content(schema = @Schema(example = "{\n  \"token\": \"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...\",\n  \"userInfo\": {\n    \"id\": 1,\n    \"openid\": \"wx_openid_123\",\n    \"nickname\": \"微信用户_abcd1234\",\n    \"avatarUrl\": \"https://...\",\n    \"createdAt\": \"2024-01-01T12:00:00\"\n  }\n}"))),
            @ApiResponse(responseCode = "400", description = "登录凭证code不能为空"),
            @ApiResponse(responseCode = "500", description = "登录失败（微信API调用失败或处理异常），包含具体错误信息")
    })
    public Map<String, Object> login(String code) {

        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("登录凭证code不能为空");
        }

        try {
            // 1. 向微信服务器发送请求，获取openid
            String openid = getOpenidFromWeChat(code.trim());

            // 2. 根据openid查找或创建用户
            User user = userService.findOrCreateUserByOpenid(openid);

            // 3. 生成JWT token
            String token = jwtUtil.generateToken(user.getId(), user.getOpenid());


            // 4. 构造返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("userInfo", user);

            return result;

        } catch (Exception e) {
            throw new RuntimeException("微信登录处理失败: " + e.getMessage(), e);
        }
    }

    /**
     * 调用微信API获取用户OpenID
     *
     * <p>该方法封装了与微信jscode2session接口的交互逻辑，负责将小程序的临时code
     * 换取用户的OpenID。这是微信登录流程中的关键步骤。</p>
     *
     * <p>API调用详情：</p>
     * <ul>
     *   <li>接口地址：https://api.weixin.qq.com/sns/jscode2session</li>
     *   <li>请求方式：GET</li>
     *   <li>必需参数：appid, secret, js_code, grant_type</li>
     * </ul>
     */
    private String getOpenidFromWeChat(String code) {
        // 构建微信API请求URL
        String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                appid, secret, code
        );

        try {
            // 发送HTTP GET请求到微信服务器
            String response = HttpUtil.get(url);

            // 解析JSON响应
            JSONObject jsonResponse = JSONUtil.parseObj(response);

            // 检查微信API是否返回错误
            if (jsonResponse.containsKey("errcode")) {
                int errcode = jsonResponse.getInt("errcode");
                String errmsg = jsonResponse.getStr("errmsg");

                // 根据错误码提供更友好的错误信息
                String friendlyMessage = getFriendlyErrorMessage(errcode, errmsg);
                throw new RuntimeException("微信API调用失败: " + friendlyMessage);
            }

            // 提取OpenID
            String openid = jsonResponse.getStr("openid");
            if (openid == null || openid.trim().isEmpty()) {
                throw new RuntimeException("微信API响应中缺少OpenID字段");
            }

            return openid.trim();

        } catch (Exception e) {
            // 如果是RuntimeException，直接重新抛出
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            // 其他异常包装为RuntimeException
            throw new RuntimeException("调用微信API时发生异常: " + e.getMessage(), e);
        }
    }

    /**
     * 将微信API错误码转换为友好的错误信息
     *
     * @param errcode 微信API错误码
     * @param errmsg 微信API错误信息
     * @return 友好的错误信息
     */
    private String getFriendlyErrorMessage(int errcode, String errmsg) {
        switch (errcode) {
            case 40029:
                return "登录凭证无效，请重新登录";
            case 45011:
                return "API调用频率过高，请稍后再试";
            case 40013:
                return "不合法的AppID，请检查小程序配置";
            case 40125:
                return "不合法的AppSecret，请检查小程序配置";
            default:
                return String.format("错误码：%d，错误信息：%s", errcode, errmsg);
        }
    }
}