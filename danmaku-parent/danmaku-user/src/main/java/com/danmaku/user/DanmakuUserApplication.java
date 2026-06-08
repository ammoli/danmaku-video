package com.danmaku.user;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 用户服务启动类
 * 负责用户管理、认证授权等功能
 */
@SpringBootApplication(scanBasePackages = "com.danmaku")
@MapperScan("com.danmaku.user.mapper")
@EnableDiscoveryClient
@EnableDubbo
public class DanmakuUserApplication {

    public static void main(String[] args) {
        SpringApplication.run(DanmakuUserApplication.class, args);
    }
}
