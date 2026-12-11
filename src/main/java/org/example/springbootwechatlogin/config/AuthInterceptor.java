package org.example.springbootwechatlogin.config;

import org.example.springbootwechatlogin.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT认证拦截器
 * 
 * <p>该拦截器实现了Spring MVC的HandlerInterceptor接口，负责在请求到达控制器方法之前
 * 进行JWT令牌的验证。它是整个应用安全体系的核心组件之一。</p>
 * 
 * <p>主要功能：</p>
 * <ul>
 *   <li>拦截所有需要认证的API请求</li>
 *   <li>验证Authorization头中的Bearer Token</li>
 *   <li>解析JWT令牌获取用户信息</li>
 *   <li>将用户ID传递给后续的控制器方法</li>
 *   <li>对无效请求返回401未授权错误</li>
 * </ul>
 * 
 * <p>拦截规则：</p>
 * <ul>
 *   <li>拦截所有/api/v1/**路径的请求</li>
 *   <li>排除/api/v1/auth/login登录接口</li>
 *   <li>静态资源请求不被拦截</li>
 * </ul>
 * 
 * <p>验证流程：</p>
 * <ol>
 *   <li>检查Authorization请求头是否存在</li>
 *   <li>验证是否以"Bearer "开头</li>
 *   <li>提取并验证JWT令牌</li>
 *   <li>从令牌中解析出用户ID</li>
 *   <li>将用户ID存储到request属性中</li>
 * </ol>
 * 
 * <p>安全特性：</p>
 * <ul>
 *   <li>使用标准的Bearer Token认证机制</li>
 *   <li>自动验证令牌的签名和过期时间</li>
 *   <li>对无效请求返回明确的错误信息</li>
 *   <li>防止未授权访问受保护的资源</li>
 * </ul>
 *
 * @author SpringBootWechatLogin
 * @version 1.0.0
 * @since 2024-01-01
 * @see org.springframework.web.servlet.HandlerInterceptor
 * @see org.example.springbootwechatlogin.util.JwtUtil
 */
@Component // Spring注解：将此类注册为Spring容器中的Bean
public class AuthInterceptor implements HandlerInterceptor {

    /**
     * JWT工具类
     * 
     * <p>用于验证和解析JWT令牌，获取其中的用户信息。</p>
     */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 请求预处理方法
     * 
     * <p>这是HandlerInterceptor接口的核心方法，在每个HTTP请求到达目标Controller方法之前被调用。
     * 该方法负责执行JWT令牌的验证逻辑，决定请求是否可以继续处理。</p>
     * 
     * <p>处理逻辑：</p>
     * <ol>
     *   <li>从HTTP请求头中获取Authorization字段</li>
     *   <li>验证Authorization头的格式是否符合Bearer Token标准</li>
     *   <li>提取JWT令牌并调用JwtUtil进行验证</li>
     *   <li>从令牌中解析出用户ID</li>
     *   <li>将用户ID存储到request属性中供后续使用</li>
     *   <li>根据验证结果决定是否放行请求</li>
     * </ol>
     * 
     * <p>错误处理：</p>
     * <ul>
     *   <li>缺少Authorization头：返回401状态码和错误信息</li>
     *   <li>Authorization头格式错误：返回401状态码和错误信息</li>
     *   <li>JWT令牌无效或过期：返回401状态码和错误信息</li>
     *   <li>其他异常：返回401状态码和通用错误信息</li>
     * </ul>
     * 
     * <p>成功验证后的副作用：</p>
     * <ul>
     *   <li>在request中设置"userId"属性，值为Long类型的用户ID</li>
     *   <li>Controller方法可以通过request.getAttribute("userId")获取当前用户ID</li>
     * </ul>
     * 
     * @param request  HTTP请求对象，包含客户端发送的所有请求信息
     * @param response HTTP响应对象，用于向客户端发送响应
     * @param handler  处理器对象，通常是Controller方法的Method对象
     * @return boolean 返回值决定请求流程：
     *                 <ul>
     *                   <li>true：验证通过，继续执行后续的拦截器和Controller方法</li>
     *                   <li>false：验证失败，中断请求处理流程，直接返回响应</li>
     *                 </ul>
     * @throws Exception 当处理过程中发生异常时抛出
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 获取Authorization请求头
        String authorizationHeader = request.getHeader("Authorization");

        // 2. 检查Authorization头是否存在且格式正确
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            // 设置响应状态码为401未授权
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"未授权：缺少或无效的Authorization头\"}");
            return false; // 中断请求处理
        }

        try {
            // 3. 提取JWT令牌（去掉"Bearer "前缀，长度为7）
            String token = authorizationHeader.substring(7);

            // 4. 使用JwtUtil解析Token获取用户ID
            Long waiter_id = jwtUtil.extractwaiter_id(token);

            // 5. 将用户ID存储到请求属性中，供Controller方法使用
            request.setAttribute("waiter_id", waiter_id);
            System.out.println("拦截器获取到的服务员id是:" + waiter_id+"并且存放到了request中");

            return true; // 验证通过，继续处理请求

        } catch (Exception e) {
            // 6. JWT令牌无效、过期或解析失败
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"未授权：Token无效或已过期\"}");
            return false; // 中断请求处理
        }
    }
}
