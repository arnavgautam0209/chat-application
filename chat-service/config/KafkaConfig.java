package com.chat.chatservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Kafka Configuration
 * 
 * Interview Note: Auto-creates topics on application startup
 * In production, topics would be pre-created by ops team
 */
@Configuration
public class KafkaConfig {
    
    @Bean
    public NewTopic messageSentTopic() {
        return TopicBuilder.name("message.sent")
                .partitions(3)
                .replicas(1)
                .build();
    }
    
    @Bean
    public NewTopic messageReadTopic() {
        return TopicBuilder.name("message.read")
                .partitions(3)
                .replicas(1)
                .build();
    }
    
    @Bean
    public NewTopic userOnlineTopic() {
        return TopicBuilder.name("user.online")
                .partitions(3)
                .replicas(1)
                .build();
    }
    
    @Bean
    public NewTopic userOfflineTopic() {
        return TopicBuilder.name("user.offline")
                .partitions(3)
                .replicas(1)
                .build();
    }
}