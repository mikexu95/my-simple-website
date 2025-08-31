package com.example.xiaobaidemo.controller;

import com.example.xiaobaidemo.Role;
import com.example.xiaobaidemo.dao.User;
import com.example.xiaobaidemo.dao.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class RegisterController {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;


    @GetMapping("/register")//只展示注册页面
    public String registerForm() {
        return "register";
    }

    //@RequestParam从URL查询参数或表单数据中提取值
    @PostMapping("/register")//提交注册表单
    public String register(@RequestParam("username") String username,
                           @RequestParam("password") String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            return "redirect:/register?error";
        }
        userRepository.save(
                User.builder()
                        .username(username)
                        .password(encoder.encode(password))
                        .role(Role.USER)
                        .build()
        );
        return "redirect:/login";
    }

}
