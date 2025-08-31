package com.example.xiaobaidemo.like;

public interface LikeService {
    //处理点赞或者取消点赞
    void likeOrUnlikeArticle(Long userId,Long articleId);
    //获取文章点赞状态
    LikeStatusVO getArticleLikeStatus(Long userId,Long articleId);
}
