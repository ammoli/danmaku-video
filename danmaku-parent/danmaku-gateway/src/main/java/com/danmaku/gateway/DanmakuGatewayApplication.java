package com.danmaku.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 网关服务启动类
 * 负责路由转发、权限校验等网关功能
 * 排除数据源自动配置，因为网关不需要数据库
 */
@SpringBootApplication(scanBasePackages = "com.danmaku",
    exclude = {
        DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class
    })
@EnableDiscoveryClient
public class DanmakuGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(DanmakuGatewayApplication.class, args);
    }
}
