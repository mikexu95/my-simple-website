package com.example.xiaobaidemo.dao;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "t_article")
/*四个lombok注解*/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Article {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, length = 254,nullable = false)//长度255就变灰色了
    private String title;
    @Column(nullable = false, columnDefinition = "TEXT")//在这里表示content列将使用数据库的TEXT类型来存储, 6 万字符以内
    private String content;
    /**
     * 这是一个JPA关联关系注解，表示"多对一"关系
     * 这里表示多篇文章(Article)可以属于一个用户(User)
     * fetch = FetchType.LAZY表示懒加载，即只有在真正访问author属性时才会从数据库加载关联的User对象
     * */
    @ManyToOne(fetch = FetchType.LAZY)
    //指定关联字段在数据库中的列名
    //name = "user_id"表示在t_article表中会有一个user_id列作为外键
    @JoinColumn(name = "user_id", nullable = false)
    //@JsonBackReference // 表示这是"反向"引用
    //@JsonIgnore // 忽略此属性的序列化
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User author;
    @Column(nullable = false)
    private LocalDateTime createdAt;
    @Column(nullable = false)
    private LocalDateTime updatedAt;

}
