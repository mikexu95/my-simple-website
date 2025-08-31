package com.example.xiaobaidemo.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * ArticleRepository 接口是一个 Spring Data JPA 仓库接口，它扩展了 JpaRepository<Article, Long>，
 * 提供了对 Article 实体（对应数据库表 t_article）的基本 CRUD（增删改查）操作，并额外定义了三个自定义查询方法。
 * 这些方法可以直接在 Service 层调用，无需手动编写 SQL，Spring Data JPA 会自动生成并执行查询。*/
public interface ArticleRepository extends JpaRepository<Article, Long> {
    // 一次性把 author 也 JOIN 出来
    //@EntityGraph(attributePaths = "author")
    List<Article> findByOrderByCreatedAtDesc();

    List<Article> findByAuthorOrderByCreatedAtDesc(User author);

    Optional<Article> findByIdAndAuthor(Long id, User author);

    Page<Article> findByAuthor(User author, Pageable pageable);
}

