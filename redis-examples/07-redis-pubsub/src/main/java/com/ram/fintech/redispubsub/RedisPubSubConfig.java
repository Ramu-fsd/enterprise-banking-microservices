package com.ram.fintech.redispubsub;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

@Configuration
public class RedisPubSubConfig {
    public static final String PAYMENT_STATUS_CHANNEL = "payments.status";

    @Bean
    ChannelTopic paymentStatusTopic() {
        return new ChannelTopic(PAYMENT_STATUS_CHANNEL);
    }

    @Bean
    RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory, PaymentStatusSubscriber subscriber,
            ChannelTopic paymentStatusTopic) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(subscriber, paymentStatusTopic);
        return container;
    }
}
