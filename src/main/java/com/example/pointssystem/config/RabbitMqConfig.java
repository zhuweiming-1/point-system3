// src/main/java/com/example/pointssystem/config/RabbitMqConfig.java
package com.example.pointssystem.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String POINTS_EXCHANGE = "points_exchange";
    public static final String POINTS_QUEUE = "points_queue";
    public static final String POINTS_ROUTING_KEY = "points_routing_key";

    @Bean
    public Queue pointsQueue() {
        return new Queue(POINTS_QUEUE, true);
    }

    @Bean
    public DirectExchange pointsExchange() {
        return new DirectExchange(POINTS_EXCHANGE, true, false);
    }

    @Bean
    public Binding bindingPoints(Queue pointsQueue, DirectExchange pointsExchange) {
        return BindingBuilder.bind(pointsQueue).to(pointsExchange).with(POINTS_ROUTING_KEY);
    }
}