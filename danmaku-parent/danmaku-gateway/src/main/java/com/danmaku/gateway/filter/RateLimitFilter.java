package com.danmaku.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;

/**
 * 限流全局过滤器
 * 基于Redis实现滑动窗口限流算法，防止恶意请求
 */
@Slf4j
@Component
public class RateLimitFilter implements GlobalFilter, Ordered {

    /**
     * 响应式Redis模板
     */
    private final ReactiveRedisTemplate<String, String> reactiveRedisTemplate;

    /**
     * 每分钟最大请求数
     */
    private static final int MAX_REQUESTS_PER_MINUTE = 120;
    /**
     * 每秒最大请求数
     */
    private static final int MAX_REQUESTS_PER_SECOND = 30;

    /**
     * 构造函数注入ReactiveRedisTemplate
     *
     * @param reactiveRedisTemplate 响应式Redis模板
     */
    public RateLimitFilter(ReactiveRedisTemplate<String, String> reactiveRedisTemplate) {
        this.reactiveRedisTemplate = reactiveRedisTemplate;
    }

    /**
     * 过滤器核心方法
     * 对WebSocket请求跳过限流，对其他请求进行秒级和分钟级限流检查
     *
     * @param exchange 服务器交换对象
     * @param chain    过滤器链
     * @return Mono<Void>
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // WebSocket请求跳过限流
        String upgrade = exchange.getRequest().getHeaders().getFirst(HttpHeaders.UPGRADE);
        if ("websocket".equalsIgnoreCase(upgrade)) {
            return chain.filter(exchange);
        }

        // 获取客户端IP地址
        String clientIp = exchange.getRequest().getRemoteAddress() != null
                ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                : "unknown";

        // 构建Redis键：秒级和分钟级
        String secondKey = "rate_limit:" + clientIp + ":s:" + Instant.now().getEpochSecond();
        String minuteKey = "rate_limit:" + clientIp + ":m:" + (Instant.now().getEpochSecond() / 60);

        return reactiveRedisTemplate.opsForValue().increment(secondKey)
                .flatMap(secondCount -> {
                    if (secondCount == 1) {
                        reactiveRedisTemplate.expire(secondKey, Duration.ofSeconds(2)).subscribe();
                    }
                    if (secondCount > MAX_REQUESTS_PER_SECOND) {
                        log.warn("Rate limit exceeded for IP: {}, count: {}/s", clientIp, secondCount);
                        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                        return exchange.getResponse().setComplete();
                    }
                    return reactiveRedisTemplate.opsForValue().increment(minuteKey)
                            .flatMap(minuteCount -> {
                                if (minuteCount == 1) {
                                    reactiveRedisTemplate.expire(minuteKey, Duration.ofSeconds(61)).subscribe();
                                }
                                if (minuteCount > MAX_REQUESTS_PER_MINUTE) {
                                    log.warn("Rate limit exceeded for IP: {}, count: {}/min", clientIp, minuteCount);
                                    exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                                    return exchange.getResponse().setComplete();
                                }
                                return chain.filter(exchange);
                            });
                })
                .onErrorResume(e -> chain.filter(exchange));
    }

    /**
     * 获取过滤器顺序
     * 值越小优先级越高
     *
     * @return 过滤器顺序
     */
    @Override
    public int getOrder() {
        return -2;
    }
}
