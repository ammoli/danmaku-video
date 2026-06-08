package com.danmaku.danmaku.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String DANMAKU_QUEUE = "danmaku.queue";
    public static final String DANMAKU_EXCHANGE = "danmaku.exchange";
    public static final String DANMAKU_ROUTING_KEY = "danmaku.send";

    @Bean
    public Queue danmakuQueue() {
        return new Queue(DANMAKU_QUEUE, true);
    }

    @Bean
    public DirectExchange danmakuExchange() {
        return new DirectExchange(DANMAKU_EXCHANGE, true, false);
    }

    @Bean
    public Binding danmakuBinding() {
        return BindingBuilder.bind(danmakuQueue())
                .to(danmakuExchange())
                .with(DANMAKU_ROUTING_KEY);
    }
}
