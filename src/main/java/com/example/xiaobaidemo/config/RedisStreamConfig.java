package com.example.xiaobaidemo.config;

import com.example.xiaobaidemo.constants.RedisStreamConstants;
import com.example.xiaobaidemo.dto.event.ArticleEventDTO;
import com.example.xiaobaidemo.redisSream.ArticleStreamConsumer;
import io.lettuce.core.RedisBusyException;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import java.time.Duration;

@Slf4j
@Configuration
public class RedisStreamConfig {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private ArticleStreamConsumer articleStreamConsumer;

    @PostConstruct
    private void createConsumerGroup() {
        String streamKey = RedisStreamConstants.ARTICLE_STREAM_KEY;
        String groupName = ArticleStreamConsumer.GROUP_NAME;
        try {
            redisTemplate.opsForStream().createGroup(streamKey, ReadOffset.latest(), groupName);
            log.info("成功创建 Redis Stream 消费者组: [{}], Stream Key: [{}]", groupName, streamKey);
        } catch (RedisSystemException e) {
            if (e.getCause() instanceof RedisBusyException) {
                log.info("消费者组 [{}] 已存在，无需重复创建。", groupName);
            } else {
                log.error("创建消费者组时发生异常", e);
            }
        }
    }

    @Bean(initMethod = "start", destroyMethod = "stop")
    public StreamMessageListenerContainer<String, ObjectRecord<String, ArticleEventDTO>> streamMessageListenerContainer(
            RedisConnectionFactory connectionFactory) {

        // 1. 创建一个精确定义了泛型类型的 Options 对象
        StreamMessageListenerContainer.StreamMessageListenerContainerOptions<String, ObjectRecord<String, ArticleEventDTO>> options =
                StreamMessageListenerContainer.StreamMessageListenerContainerOptions.builder()
                        .pollTimeout(Duration.ofSeconds(1))
                        .targetType(ArticleEventDTO.class)
                        .build();

        // 2. 使用【接收 Options 的那个 create 方法】，这是整个问题的关键
        // Spring 会根据传入的 options 的泛型，正确推断出返回的 container 的泛型
        StreamMessageListenerContainer<String, ObjectRecord<String, ArticleEventDTO>> container =
                StreamMessageListenerContainer.create(connectionFactory, options);

        // 3. 进行订阅，此时 container 和 listener 的类型已经完美匹配
        container.receive(
                Consumer.from(ArticleStreamConsumer.GROUP_NAME, "consumer-1"),
                StreamOffset.create(RedisStreamConstants.ARTICLE_STREAM_KEY, ReadOffset.lastConsumed()),
                articleStreamConsumer
        );

        return container;
    }
}