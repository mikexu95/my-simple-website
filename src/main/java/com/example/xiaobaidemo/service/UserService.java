//package com.example.xiaobaidemo.service;
//
//
//import com.example.xiaobaidemo.dao.User;
//import com.example.xiaobaidemo.dao.UserRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//@Service
//public class UserService {
//
//
//    private final UserRepository userRepository;
//    public UserService(UserRepository userRepository) {
//        this.userRepository = userRepository;
//    }
//
//    public SaResult login(String username, String password) {
//        // 1. 查询用户
//        User user = userRepository.findByUsername(username).orElse(null);
//        if (user == null) {
//            return SaResult.error("用户不存在");
//        }
//
//        // 2. 比对密码（你需要实现密码验证逻辑）
//        if (!password.equals(user.getPassword())) { // 这里应该使用你自己的密码验证方式
//            return SaResult.error("密码错误");
//        }
//
//        // 3. 登录成功，将用户信息保存到 Sa-Token 中
//        StpUtil.login(user.getId());
//        return SaResult.ok("登录成功").setData(StpUtil.getTokenInfo());
//    }
//
//    public void logout() {
//        StpUtil.logout();
//    }
//}
