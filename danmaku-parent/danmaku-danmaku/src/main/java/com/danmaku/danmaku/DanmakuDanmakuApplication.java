package com.danmaku.danmaku;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 弹幕服务启动类
 * 负责弹幕发送、实时推送等核心功能
 */
@SpringBootApplication(scanBasePackages = "com.danmaku")
@MapperScan("com.danmaku.danmaku.mapper")
@EnableDiscoveryClient
@EnableDubbo
public class DanmakuDanmakuApplication {

    public static void main(String[] args) {
        SpringApplication.run(DanmakuDanmakuApplication.class, args);
    }
}
