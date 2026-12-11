package org.example.springbootwechatlogin.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC Web配置类
 * 
 * <p>该配置类实现了WebMvcConfigurer接口，负责配置Spring MVC的各项功能。
 * 它是整个应用Web层配置的中心，统一管理拦截器、静态资源等配置。</p>
 * 
 * <p>主要功能：</p>
 * <ul>
 *   <li>注册JWT认证拦截器，实现API访问控制</li>
 *   <li>配置静态资源映射，支持文件访问</li>
 *   <li>设置拦截器的作用范围和排除规则</li>
 * </ul>
 * 
 * <p>拦截器配置：</p>
 * <ul>
 *   <li>拦截路径：/api/v1/**（所有API接口）</li>
 *   <li>排除路径：/api/v1/auth/login（登录接口）</li>
 *   <li>静态资源不被拦截</li>
 * </ul>
 * 
 * <p>静态资源配置：</p>
 * <ul>
 *   <li>将URL路径映射到本地文件系统</li>
 *   <li>支持通过HTTP直接访问上传的文件</li>
 *   <li>自动处理文件MIME类型</li>
 * </ul>
 * 
 * <p>配置示例：</p>
 * <pre>
 * # application.yml
 * file:
 *   upload-path: D:/dev/uploads/          # 本地存储路径
 *   access-url-prefix: /uploads/          # URL访问前缀
 * </pre>
 * 
 * <p>访问示例：</p>
 * <pre>
 * 文件存储位置：D:/dev/uploads/avatar.jpg
 * 访问URL：http://localhost:8080/uploads/avatar.jpg
 * </pre>
 *
 * @author SpringBootWechatLogin
 * @version 1.0.0
 * @since 2024-01-01
 * @see org.springframework.web.servlet.config.annotation.WebMvcConfigurer
 * @see org.example.springbootwechatlogin.config.AuthInterceptor
 */

@Configuration // Spring注解：标记这是一个配置类
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * JWT认证拦截器实例
     * 
     * <p>通过依赖注入获取认证拦截器，用于注册到Spring MVC的拦截器链中。</p>
     */
    // 1. 自动注入拦截器（必须是Spring管理的Bean，即加了@Component的拦截器）
    @Autowired
    private AuthInterceptor authInterceptor; // 这里不能手动 new！

    /**
     * 文件访问URL前缀
     * 
     * <p>从配置文件中读取的URL路径前缀，用于构造静态资源的访问路径。
     * 该前缀会被映射到实际的文件存储目录。</p>
     */
    @Value("${file.access-url-prefix}")
    private String accessUrlPrefix;

    /**
     * 文件上传保存路径
     * 
     * <p>从配置文件中读取的本地文件系统路径，指向实际存储文件的目录。
     * 该路径必须是绝对路径且具有读写权限。</p>
     */
    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 注册拦截器配置
     * 
     * <p>该方法负责向Spring MVC注册JWT认证拦截器，并配置其作用范围。
     * 通过精确的路径匹配和排除规则，实现灵活的访问控制。</p>
     * 
     * <p>拦截规则：</p>
     * <ul>
     *   <li>拦截范围：/api/v1/** - 所有API接口</li>
     *   <li>排除范围：/api/v1/auth/login - 登录接口</li>
     * </ul>
     * 
     * <p>访问控制策略：</p>
     * <ul>
     *   <li>公开访问：登录接口无需认证</li>
     *   <li>受保护访问：其他所有API都需要有效JWT令牌</li>
     *   <li>静态资源：不被拦截，可直接访问</li>
     * </ul>
     * 
     * <p>执行顺序：</p>
     * <ol>
     *   <li>检查请求路径是否匹配拦截模式</li>
     *   <li>检查是否在排除列表中</li>
     *   <li>如果需要拦截，调用AuthInterceptor.preHandle()</li>
     *   <li>根据拦截器返回值决定是否继续处理</li>
     * </ol>
     * 
     * @param registry Spring MVC提供的拦截器注册器，用于注册和配置拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/v1/**") // 拦截所有/api/v1/下的接口
                .addPathPatterns("/api/order/**")//拦截订单创建接口 使得waiter_id字段被添加到请求体中
                .addPathPatterns("/api/table/**")//拦截开台等接口 使得waiter_id字段被添加到请求体中
                .excludePathPatterns(
                        "/api/v1/auth/login", // 登录接口不拦截
                        "/api/v1/menu/**",    // 菜单查询接口不拦截
                        "/api/v1/table/**"    // 餐桌查询接口不拦截
                );
    }

    /**
     * 配置静态资源处理器
     * 
     * <p>该方法配置Spring MVC的静态资源处理机制，将特定的URL路径映射到
     * 本地文件系统的目录，使上传的文件可以通过HTTP URL直接访问。</p>
     * 
     * <p>映射规则：</p>
     * <ul>
     *   <li>URL模式：{accessUrlPrefix}** - 匹配所有以前缀开头的URL</li>
     *   <li>文件位置：file:{uploadPath} - 指向本地文件系统路径</li>
     * </ul>
     * 
     * <p>访问示例：</p>
     * <pre>
     * 配置值：
     *   accessUrlPrefix = "/uploads/"
     *   uploadPath = "D:/dev/uploads/"
     * 
     * 文件存储：D:/dev/uploads/avatar.jpg
     * 访问URL：http://localhost:8080/uploads/avatar.jpg
     * </pre>
     * 
     * <p>功能特性：</p>
     * <ul>
     *   <li>自动处理文件MIME类型识别</li>
     *   <li>支持浏览器缓存机制</li>
     *   <li>支持范围请求（Range Requests）</li>
     *   <li>自动处理304 Not Modified响应</li>
     * </ul>
     * 
     * <p>安全注意事项：</p>
     * <ul>
     *   <li>只映射指定目录下的文件，防止路径遍历攻击</li>
     *   <li>不需要认证即可访问，适合公开资源</li>
     *   <li>建议配置Nginx等反向代理处理静态文件</li>
     * </ul>
     * 
     * @param registry Spring MVC提供的资源处理器注册器，用于注册和配置静态资源处理器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源映射
        // URL模式：/uploads/** 映射到 file:D:/dev/uploads/
        registry.addResourceHandler(accessUrlPrefix + "**")
                .addResourceLocations("file:" + uploadPath);
    }

}
