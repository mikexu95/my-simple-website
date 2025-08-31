package com.example.xiaobaidemo.controller;


//import com.example.xiaobaidemo.service.UserService;

import com.example.xiaobaidemo.service.JpaUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Controller
public class LoginController {

    private final JpaUserDetailsService jpaUserDetailsService;

    public LoginController(JpaUserDetailsService jpaUserDetailsService) {
        this.jpaUserDetailsService = jpaUserDetailsService;
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login"; // 返回登录页面视图
    }

    //这个POST映射实际上应该由Spring Security处理
    //如果您使用Spring Security，可以删除这个方法
    @PostMapping("/login")
    public String processLogin() {
        // 这里应该处理登录逻辑，但通常由Spring Security处理
        return "redirect:/"; // 登录成功后重定向到首页
    }
    //@PostMapping("/login")
    //public String processLogin(
    //        @RequestParam String username,
    //        @RequestParam String password,
    //        Model model) {
    //
    //    // 调用 UserService 进行登录验证
    //    try {
    //        var result = userService.login(username, password);
    //
    //        // 判断登录是否成功
    //        if (result.getCode() == 200) {
    //            // 登录成功，重定向到首页
    //            return "redirect:/";
    //        } else {
    //            // 登录失败，返回登录页面并显示错误信息
    //            model.addAttribute("error", result.getMsg());
    //            return "login";
    //        }
    //    } catch (Exception e) {
    //        model.addAttribute("error", "登录过程中发生错误");
    //        return "login";
    //    }
    //}

    @GetMapping("/logout")
    public String logout() {

        return "redirect:/login?logout";
    }


    @GetMapping("/profile")
    public String profile() {
        return "profile";
    }
}
