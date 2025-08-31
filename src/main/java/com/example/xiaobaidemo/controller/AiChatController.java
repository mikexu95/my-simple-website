package com.example.xiaobaidemo.controller;

import com.example.xiaobaidemo.ai.DeepSeekClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")//定义这个Controller下所有接口基础路径
public class AiChatController {
    @Autowired
    private DeepSeekClient deepSeekClient;

    @PostMapping("/chat")
    public String chat(@RequestParam("message") String message) {
        return deepSeekClient.chatWithAI(message);
    }
}
