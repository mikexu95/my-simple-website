package com.example.xiaobaidemo.controller;


import com.example.xiaobaidemo.service.ArticleService;
import com.example.xiaobaidemo.service.VisitCounterService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Controller
public class HelloController {
    private final VisitCounterService visitCounterService;
    private final ArticleService articleService;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yy-MM-dd HH:mm:ss");

    public HelloController(VisitCounterService visitCounterService, ArticleService articleService) {
        this.visitCounterService = visitCounterService;
        this.articleService = articleService;
    }


    @GetMapping({"/", "/home", "/hello"})
    public String hello(Model model, Principal principal) {

        // 处理未登录情况
        if (principal == null) {
            model.addAttribute("username", "访客");  // 默认用户名
        } else {
            model.addAttribute("username", principal.getName());  // 已登录用户
        }
        //增加访问量并获取最近三天访问量传给模板
        visitCounterService.incrementAndGetCount();

        //将数据添加到模型
        model.addAttribute("currentTime", LocalDateTime.now());
        model.addAttribute("visitCounts", visitCounterService.getRecentDaysCounts());
        model.addAttribute("message", "祝你今天开心");

        model.addAttribute("articles", articleService.getAllArticles());

        return "home";//返回的是hello.html这个名称，没有后缀

    }

}
