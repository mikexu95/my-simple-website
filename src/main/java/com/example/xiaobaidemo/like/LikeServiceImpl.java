package com.example.xiaobaidemo.like;

import com.example.xiaobaidemo.AppConstants;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

@Service
public class LikeServiceImpl implements LikeService {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void likeOrUnlikeArticle(Long userId, Long articleId) {
        String key = getArticleLikesKey(articleId);
        //判断用户是否已经点赞
        Double score = redisTemplate.opsForZSet().score(key, userId.toString());
        if (score != null) {
            //已点赞，取消点赞（移除用户）
            redisTemplate.opsForZSet().remove(key, userId.toString());
            System.out.println("User" + userId + "unliked article" + articleId);
        } else {
            //未点赞，进行点赞（添加用户，分数为当前时间戳）
            long timestamp = System.currentTimeMillis();
            redisTemplate.opsForZSet().add(key, userId.toString(), timestamp);
            System.out.println("User" + userId + "liked article" + articleId);
            //给key设置有限期，防止长期占用内存
            redisTemplate.expire(key,30, TimeUnit.DAYS);
        }
    }

    private String getArticleLikesKey(Long articleId) {
        return AppConstants.ARTICLE_LIKES_KEY_PREFIX + articleId;
    }

    @Override
    public LikeStatusVO getArticleLikeStatus(Long userId, Long articleId) {
        String key = getArticleLikesKey(articleId);
        LikeStatusVO status = new LikeStatusVO();

        //1.查询用户是否点赞
        Double score = redisTemplate.opsForZSet().score(key, userId.toString());
        status.setLikedByCurrentUser(score!=null);

        //2.查询文章总点赞数
        Long totalLikes = redisTemplate.opsForZSet().size(key);
        status.setTotalLikes(totalLikes!=null?totalLikes:0L);

        return status;
    }
}
