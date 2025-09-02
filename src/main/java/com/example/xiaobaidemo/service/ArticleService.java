package com.example.xiaobaidemo.service;

import com.example.xiaobaidemo.constants.AppConstants;
import com.example.xiaobaidemo.dao.Article;
import com.example.xiaobaidemo.dao.ArticleRepository;
import com.example.xiaobaidemo.dao.User;
import com.example.xiaobaidemo.dto.ArticleCacheDTO;
import com.example.xiaobaidemo.dto.PageDTO;
import com.example.xiaobaidemo.dto.event.ArticleEventDTO;
import com.example.xiaobaidemo.exception.ResourceNotFoundException;
import com.example.xiaobaidemo.redisSream.ArticleMessageProducer;
import jakarta.annotation.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class ArticleService {
    private final ArticleRepository articleRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    @Resource
    private ArticleMessageProducer articleMessageProducer;

    public ArticleService(ArticleRepository articleRepository, RedisTemplate<String, Object> redisTemplate) {
        this.articleRepository = articleRepository;
        this.redisTemplate = redisTemplate;
    }

    @SuppressWarnings("unchecked")
//注解用于抑制 Java 编译器对未检查类型转换的警告。在此方法中，从 Redis 获取缓存时，将 Object 类型强制转换为 List<Article> 可能引发未检查转换警告，该注解用于避免此警告。
    // 修改getAllArticles方法，返回DTO列表
    public List<ArticleCacheDTO> getAllArticles() {
        String cacheKey = AppConstants.ARTICLES_CACHE_KEY;
        ValueOperations<String, Object> ops = redisTemplate.opsForValue();
        List<ArticleCacheDTO> cachedArticles = (List<ArticleCacheDTO>) ops.get(cacheKey);

        if (cachedArticles != null) {
            return cachedArticles;
        }

        List<Article> articles = articleRepository.findByOrderByCreatedAtDesc();
        List<ArticleCacheDTO> articleDTOs = articles.stream()
                .map(ArticleCacheDTO::new)
                .collect(Collectors.toList());

        ops.set(cacheKey, articleDTOs, 45, TimeUnit.MINUTES);
        return articleDTOs;
    }

    // 修改分页方法，返回我们自定义的 PageDTO
    public PageDTO<ArticleCacheDTO> getAllArticles(Pageable pageable) {
        String cacheKey = AppConstants.ARTICLES_CACHE_KEY + "_page_" + pageable.getPageNumber();
        ValueOperations<String, Object> ops = redisTemplate.opsForValue();

        // 尝试从缓存获取 PageDTO
        PageDTO<ArticleCacheDTO> cachedPage = (PageDTO<ArticleCacheDTO>) ops.get(cacheKey);
        if (cachedPage != null) {
            return cachedPage;
        }

        // 从数据库查询原始 Page 对象
        Page<Article> page = articleRepository.findAll(pageable);
        // 转换为 Page<ArticleCacheDTO>
        Page<ArticleCacheDTO> dtoPage = page.map(ArticleCacheDTO::new);

        // 将 Page<ArticleCacheDTO> 的内容转换为我们自己的 PageDTO
        PageDTO<ArticleCacheDTO> pageDtoToCache = new PageDTO<>();
        pageDtoToCache.setContent(dtoPage.getContent());
        pageDtoToCache.setTotalPages(dtoPage.getTotalPages());
        pageDtoToCache.setNumber(dtoPage.getNumber());
        pageDtoToCache.setFirst(dtoPage.isFirst());
        pageDtoToCache.setLast(dtoPage.isLast());

        // 缓存这个简单的 PageDTO 对象
        ops.set(cacheKey, pageDtoToCache, 45, TimeUnit.MINUTES);

        return pageDtoToCache;
    }

    // 添加获取单个DTO的方法
    public ArticleCacheDTO getArticleDTOById(Long id) {
        Article article = getArticleById(id); // 复用已有方法
        return new ArticleCacheDTO(article);
    }

    // 添加转换方法
    private Article convertToArticle(ArticleCacheDTO dto) {
        Article article = new Article();
        article.setId(dto.getId());
        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setCreatedAt(dto.getCreatedAt());
        // 注意：这里我们不能完全重建原始的Author对象，只能设置必要的信息
        // 如果需要完整的Author对象，应该从数据库重新获取
        if (dto.getAuthorUsername() != null) {
            User author = new User();
            author.setUsername(dto.getAuthorUsername());
            article.setAuthor(author);
        }
        return article;
    }

    public List<Article> getUserArticles(User author) {
        return articleRepository.findByAuthorOrderByCreatedAtDesc(author);
    }

    public Page<Article> getUserArticles(User author, int page, int size
    ) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        return articleRepository.findByAuthor(author, pageable);
    }

    public Article createArticle(Article article, User author) {
        // 更严格的标题长度控制
        if (article.getTitle() != null) {
            String title = article.getTitle().trim();
            if (title.length() > 254) {
                title = title.substring(0, 254);
            }
            article.setTitle(title);
        }
        article.setAuthor(author);
        article.setCreatedAt(LocalDateTime.now());
        article.setUpdatedAt(LocalDateTime.now());
        //清除缓存，下同
        Article savedArticle = articleRepository.save(article);

        //数据库操作成功之后，发送时间消息
        if (savedArticle != null && savedArticle.getId() != null) {
            ArticleEventDTO event = new ArticleEventDTO(
                    "CREATE", // 事件类型
                    savedArticle.getId(),
                    savedArticle.getTitle(),
                    author.getId(), // 发送作者的ID
                    LocalDateTime.now()
            );
            articleMessageProducer.sendNewArticleMessage(event);
        }

        // 更新缓存而不是删除
        updateArticlesCache();
        return savedArticle;
    }

    private void updateArticlesCache() {
        // 清除所有分页缓存（简单实现）
        redisTemplate.keys(AppConstants.ARTICLES_CACHE_KEY + "_page_*")
                .forEach(redisTemplate::delete);

        // 保留原有全量缓存（给不分页的接口使用）
        List<Article> articles = articleRepository.findByOrderByCreatedAtDesc();
        List<ArticleCacheDTO> articleDTOs = articles.stream()
                .map(ArticleCacheDTO::new)
                .collect(Collectors.toList());
        redisTemplate.opsForValue().set(
                AppConstants.ARTICLES_CACHE_KEY,
                articleDTOs,
                45,
                TimeUnit.MINUTES
        );
    }

    public Article updateArticle(Long id, Article updatedArticle, User author) {
        Article article = articleRepository.findByIdAndAuthor(id, author)
                .orElseThrow(() -> new ResourceNotFoundException("文章不存在或者无权修改"));
        article.setTitle(updatedArticle.getTitle());
        article.setContent(updatedArticle.getContent());
        article.setUpdatedAt(LocalDateTime.now());

        Article savedArticle = articleRepository.save(article);

        // 发送更新事件
        ArticleEventDTO event = new ArticleEventDTO(
                "UPDATE",
                savedArticle.getId(),
                savedArticle.getTitle(),
                author.getId(),
                LocalDateTime.now()
        );
        articleMessageProducer.sendNewArticleMessage(event);

        updateArticlesCache();
        return savedArticle;
    }

    public void deleteArticle(Long id, User author) {
        Article article = articleRepository.findByIdAndAuthor(id, author)
                .orElseThrow(() -> new ResourceNotFoundException("文章不存在或者无权修改"));

        // 注意：删除操作需要先发送消息，再执行删除
        // 因为删除后就无法从 article 对象获取信息了
        ArticleEventDTO event = new ArticleEventDTO(
                "DELETE",
                article.getId(),
                article.getTitle(),
                author.getId(),
                LocalDateTime.now()
        );

        articleRepository.delete(article);

        // 发送消息放在删除动作之后更好，防止消息发送成功但删除失败
        // 但需要提前把ID等信息准备好
        articleMessageProducer.sendNewArticleMessage(event);

        updateArticlesCache();
    }

    public Article getArticleById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("文章不存在"));
    }


}
