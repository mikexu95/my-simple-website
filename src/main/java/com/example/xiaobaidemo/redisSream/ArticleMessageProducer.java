package com.example.xiaobaidemo.redisSream;

import com.example.xiaobaidemo.constants.RedisStreamConstants;
import com.example.xiaobaidemo.dto.event.ArticleEventDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ArticleMessageProducer {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 发送新文章创建的事件消息
     * @param eventDTO 事件数据
     */
    public void sendNewArticleMessage(ArticleEventDTO eventDTO) {
        try {
            // 1. 创建消息记录
            // Spring Boot 3.x / Spring Data Redis 推荐使用 ObjectRecord
            // 它会自动使用我们配置的Jackson序列化器
            ObjectRecord<String, ArticleEventDTO> record = StreamRecords.newRecord()
                    .ofObject(eventDTO)
                    .withStreamKey(RedisStreamConstants.ARTICLE_STREAM_KEY);

            // 2. 发送消息
            // XADD streams:article:events * ...
            redisTemplate.opsForStream().add(record);

            log.info("成功向Redis Stream [{}] 发送消息, 文章ID: {}",
                    RedisStreamConstants.ARTICLE_STREAM_KEY, eventDTO.getArticleId());

        } catch (Exception e) {
            log.error("向Redis Stream发送文章事件消息失败", e);
            // 这里可以加入重试或失败告警逻辑
        }
    }
}
