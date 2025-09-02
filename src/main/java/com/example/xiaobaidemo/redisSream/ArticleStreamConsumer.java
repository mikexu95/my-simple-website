package com.example.xiaobaidemo.redisSream;

import com.example.xiaobaidemo.constants.RedisStreamConstants;
import com.example.xiaobaidemo.dto.event.ArticleEventDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ArticleStreamConsumer implements StreamListener<String, ObjectRecord<String, ArticleEventDTO>> {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    // 定义消费者组名
    public static final String GROUP_NAME = "group:search-indexer";

    @Override
    public void onMessage(ObjectRecord<String, ArticleEventDTO> message) {
        // message 包含了消息的所有信息：ID, stream key, value
        ArticleEventDTO eventDTO = message.getValue();

        log.info("消费到新消息！Stream: [{}], Group: [{}], MessageId: [{}], Body: {}",
                message.getStream(), GROUP_NAME, message.getId(), eventDTO);

        try {
            // 根据事件类型执行不同逻辑
            switch (eventDTO.getEventType()) {
                case "CREATE":
                    // TODO: 在这里调用 Lucene 服务，根据 articleId 创建索引
                    log.info("处理 [CREATE] 事件, 文章ID: {}", eventDTO.getArticleId());
                    break;
                case "UPDATE":
                    // TODO: 在这里调用 Lucene 服务，根据 articleId 更新索引
                    log.info("处理 [UPDATE] 事件, 文章ID: {}", eventDTO.getArticleId());
                    break;
                case "DELETE":
                    // TODO: 在这里调用 Lucene 服务，根据 articleId 删除索引
                    log.info("处理 [DELETE] 事件, 文章ID: {}", eventDTO.getArticleId());
                    break;
                default:
                    log.warn("未知的事件类型: {}", eventDTO.getEventType());
                    break;
            }

            // ！！！ 关键步骤：手动ACK，确认消息已成功处理 ！！！
            // XACK streams:article:events group:search-indexer messageId
            redisTemplate.opsForStream().acknowledge(
                    RedisStreamConstants.ARTICLE_STREAM_KEY,
                    GROUP_NAME,
                    message.getId()
            );
            log.info("消息 ACK 成功, MessageId: {}", message.getId());

        } catch (Exception e) {
            log.error("处理 Stream 消息时发生异常, MessageId: {}", message.getId(), e);
            // 异常处理逻辑，例如可以将处理失败的消息记录到死信队列
        }
    }
}
