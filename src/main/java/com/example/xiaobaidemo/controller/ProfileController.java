package com.example.xiaobaidemo.controller;


import com.example.xiaobaidemo.dao.UserRepository;
import com.example.xiaobaidemo.service.JpaUserDetailsService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller

public class ProfileController {


    private final JpaUserDetailsService userDetailsService;

    //使用构造器注入依赖
    public ProfileController(JpaUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;

    }

    @PostMapping("/profile")
    public String updateProfile(
            @RequestParam(name="currentPassword") String currentPassword,
            @RequestParam(name="newUsername",required = false) String newUsername,
            @RequestParam(name="newPassword",required = false) String newPassword) {//RedirectAttributes是MVC必学组件，以前是传Model在前端渲染，现在这个更高级，防止重复提交

        //获取当前认证用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        //调用service方法更新资料
        userDetailsService.updateProfile(
                currentUsername,
                currentPassword,
                newUsername,
                newPassword
        );
        return "redirect:/login";

    }
}
