// 创建 ArticleCacheDTO.java
package com.example.xiaobaidemo.dto;

import com.example.xiaobaidemo.like.LikeStatusVO;
import java.time.LocalDateTime;

public class ArticleCacheDTO {
    private Long id;
    private String title;
    private String content;
    private LocalDateTime createdAt;
    private String authorUsername;
    private LikeStatusVO likeStatus;
    
    // 构造函数
    public ArticleCacheDTO() {}
    
    public ArticleCacheDTO(com.example.xiaobaidemo.dao.Article article) {
        this.id = article.getId();
        this.title = article.getTitle();
        this.content = article.getContent();
        this.createdAt = article.getCreatedAt();
        if (article.getAuthor() != null) {
            this.authorUsername = article.getAuthor().getUsername();
        }
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public String getAuthorUsername() { return authorUsername; }
    public void setAuthorUsername(String authorUsername) { this.authorUsername = authorUsername; }
    
    public LikeStatusVO getLikeStatus() { return likeStatus; }
    public void setLikeStatus(LikeStatusVO likeStatus) { this.likeStatus = likeStatus; }
}
