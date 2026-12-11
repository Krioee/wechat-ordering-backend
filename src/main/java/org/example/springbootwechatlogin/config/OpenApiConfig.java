package org.example.springbootwechatlogin.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI restaurantOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("餐厅点餐系统API文档")
                        .description("服务员端微信小程序后端接口文档，包含登录、餐桌管理、菜单、订单等功能")
                        .version("1.0.0"));
    }
}