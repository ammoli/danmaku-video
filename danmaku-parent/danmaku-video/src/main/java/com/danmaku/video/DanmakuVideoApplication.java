package com.danmaku.video;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 视频服务启动类
 * 负责视频管理、评论、点赞等功能
 */
@SpringBootApplication(scanBasePackages = "com.danmaku")
@MapperScan("com.danmaku.video.mapper")
@EnableDiscoveryClient
@EnableDubbo
public class DanmakuVideoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DanmakuVideoApplication.class, args);
    }
}
