package com.example.xiaobaidemo.like;

/**
 * VO（View Object）的优势：
 * 纯前端交互对象：VO只用于 API 返回，不涉及数据库存储，所以不需要建表。
 * 灵活定制：你可以自由设计 VO的字段，不受数据库表结构限制（例如 LikeStatusVO包含 likedByCurrentUser和 totalLikes，这些可能来自 Redis，而不是 MySQL）。
 * 减少冗余代码：如果某个功能（如点赞）不需要持久化到数据库，直接使用 VO可以避免不必要的 DO和 DTO转换。
 * */
public class LikeStatusVO {

    private boolean likedByCurrentUser;
    private long totalLikes;
    public boolean isLikedByCurrentUser() {
        return likedByCurrentUser;
    }

    public void setLikedByCurrentUser(boolean likedByCurrentUser) {
        this.likedByCurrentUser = likedByCurrentUser;
    }

    public long getTotalLikes() {
        return totalLikes;
    }

    public void setTotalLikes(long totalLikes) {
        this.totalLikes = totalLikes;
    }


}
