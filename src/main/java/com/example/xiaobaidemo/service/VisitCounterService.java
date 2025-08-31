package com.example.xiaobaidemo.service;

import com.example.xiaobaidemo.AppConstants;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class VisitCounterService {
    private final StringRedisTemplate redisTemplate;
    private static final String VISIT_COUNT_KEY = "hello:visit:count";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    public VisitCounterService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    //增加计数并且返回当前值
    public long incrementAndGetCount() {
        String todayKey = getTodayKey();
        Long count = redisTemplate.opsForValue().increment(todayKey);
        redisTemplate.expire(todayKey, 30, TimeUnit.DAYS);
        return count != null ? count : 0L;
    }

    //获取最近三天的访问量
    public Map<String,Long> getRecentDaysCounts(){
        Map<String, Long> counts = new HashMap<>();
        LocalDate today = LocalDate.now();
        //当天
        counts.put("today",getCountByDate(today));
        //昨天
        counts.put("yesterday",getCountByDate(today.minusDays(1)));
        //前天
        counts.put("dayBeforeYesterday",getCountByDate(today.minusDays(2)));

        return counts;
    }

    public long getCountByDate(LocalDate date) {
        String key = VISIT_COUNT_KEY + date.format(DATE_TIME_FORMATTER);
        String count = redisTemplate.opsForValue().get(key);
        return count == null ? 0 : Long.parseLong(count);
    }

    private String getTodayKey() {
        return AppConstants.VISIT_COUNT_KEY + LocalDate.now().format(AppConstants.DATE_TIME_FORMATTER);
    }
}