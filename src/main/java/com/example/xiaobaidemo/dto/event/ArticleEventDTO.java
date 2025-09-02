package com.example.xiaobaidemo.dto.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleEventDTO implements Serializable {

    private static final long serialVersionUID = 1L; // 序列化ID

    /**
     * 事件类型, 例如 "CREATE", "UPDATE", "DELETE"
     */
    private String eventType;

    /**
     * 文章ID
     */
    private Long articleId;

    /**
     * 文章标题 (可选, 用于日志和快速识别)
     */
    private String title;

    /**
     * 操作的作者ID (可选)
     */
    private Long authorId;

    /**
     * 事件发生时间
     */
    private LocalDateTime eventTime;
}
