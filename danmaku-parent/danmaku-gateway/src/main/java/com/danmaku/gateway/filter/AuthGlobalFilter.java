package com.danmaku.gateway.filter;

import com.danmaku.common.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 认证全局过滤器
 * 对所有请求进行JWT令牌验证，白名单路径除外
 */
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    /**
     * Redis模板，用于验证Token是否有效
     */
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 白名单路径列表，这些路径不需要认证
     */
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/api/user/register",
            "/api/user/login",
            "/api/admin/login",
            "/api/video/categories",
            "/api/video/list",
            "/api/video/search",
            "/api/video/",
            "/api/comment/video/",
            "/api/danmaku/video/",
            "/api/follow/status/",
            "/ws/"
    );

    /**
     * 用户ID路径匹配模式，如 /api/user/123
     */
    private static final Pattern USER_BY_ID_PATTERN = Pattern.compile("/api/user/\\d+");

    /**
     * 过滤器核心方法
     * 验证请求的JWT令牌，并将用户信息添加到请求头中
     *
     * @param exchange 服务器交换对象
     * @param chain    过滤器链
     * @return Mono<Void>
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (isWhiteList(path)) {
            return chain.filter(exchange);
        }

        String token = request.getHeaders().getFirst("Authorization");
        if (!StringUtils.hasText(token)) {
            return unauthorized(exchange.getResponse());
        }

        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (!JwtUtil.validateToken(token)) {
            return unauthorized(exchange.getResponse());
        }

        Long userId = JwtUtil.getUserId(token);
        String username = JwtUtil.getUsername(token);
        Integer role = JwtUtil.getRole(token);

        // 检查Redis中是否存在该Token（根据角色使用不同的key前缀）
        String redisKey = (role == 1) ? "admin:token:" + userId : "user:token:" + userId;
        Object cachedToken = redisTemplate.opsForValue().get(redisKey);
        if (cachedToken == null || !token.equals(cachedToken.toString())) {
            return unauthorized(exchange.getResponse());
        }

        // 将用户信息添加到请求头中，供下游服务使用
        ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-User-Id", userId.toString())
                .header("X-Username", username)
                .header("X-Role", role.toString())
                .build();

        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    /**
     * 检查路径是否在白名单中
     *
     * @param path 请求路径
     * @return 如果在白名单中返回true，否则返回false
     */
    private boolean isWhiteList(String path) {
        for (String whitePath : WHITE_LIST) {
            if (path.startsWith(whitePath)) {
                return true;
            }
        }
        return USER_BY_ID_PATTERN.matcher(path).matches();
    }

    /**
     * 返回未授权响应
     *
     * @param response 服务器响应对象
     * @return Mono<Void>
     */
    private Mono<Void> unauthorized(ServerHttpResponse response) {
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        return response.setComplete();
    }

    /**
     * 获取过滤器顺序
     * 值越小优先级越高
     *
     * @return 过滤器顺序
     */
    @Override
    public int getOrder() {
        return -100;
    }
}
