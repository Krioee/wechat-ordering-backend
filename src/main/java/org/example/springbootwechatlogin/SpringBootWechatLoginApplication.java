package org.example.springbootwechatlogin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("org.example.springbootwechatlogin.mapper")
public class SpringBootWechatLoginApplication {
    public static void main(String[] args) {
        SpringApplication.run(SpringBootWechatLoginApplication.class, args);
    }
}