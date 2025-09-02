package com.example.xiaobaidemo.constants;

import java.time.format.DateTimeFormatter;

public class AppConstants {
    public static final String VISIT_COUNT_KEY = "hello:visit:count";
    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    public static final String ARTICLES_CACHE_KEY = "hello:articles:all";
    public static final long CACHE_EXPIRE_HOURS = 24;
    //public static final String ARTICLES_CACHE_KEY = "articles:all";

    public static final String ARTICLE_LIKES_KEY_PREFIX = "article:likes";

    //这就是常量类的特点了，方法private,但是成员变量public，和别的类不同。
    private AppConstants() {
    }
}
