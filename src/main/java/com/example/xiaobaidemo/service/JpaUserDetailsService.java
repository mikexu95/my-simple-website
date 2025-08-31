package com.example.xiaobaidemo.service;

import com.example.xiaobaidemo.dao.User;
import com.example.xiaobaidemo.dao.UserRepository;
import com.example.xiaobaidemo.dto.ProfileUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
/*repo是你的UserRepository实例，通过构造函数注入(由@RequiredArgsConstructor实现)*/
@RequiredArgsConstructor
public class JpaUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .map(u -> org.springframework.security.core.userdetails.User
                        .withUsername(u.getUsername())
                        .password(u.getPassword())
                        .roles("USER")
                        .build()
                ).orElseThrow(() -> new UsernameNotFoundException("用户不存在！"));
    }

    public void updateProfile(String currentUsername, String currentPassword, String newUsername, String newPassword ) {
        //1.查找当然用户
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new UsernameNotFoundException("当前用户不存在"));
        //2.验证当前密码是否正确
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("当前密码不正确");
        }
        //3.检查新用户名是否已被使用（如果用户名有变化）
        if (!currentUsername.equals(newUsername) &&
            userRepository.findByUsername(newUsername).isPresent()) {//optional
            throw new IllegalArgumentException("新用户名已被使用");
        }
        //4.更新用户信息并且保存更新
        user.setUsername(newUsername);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

}
