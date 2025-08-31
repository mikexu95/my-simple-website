package com.example.xiaobaidemo.controller;

import com.example.xiaobaidemo.dao.User;
import com.example.xiaobaidemo.dao.UserRepository;
import com.example.xiaobaidemo.like.LikeService;
import com.example.xiaobaidemo.like.LikeStatusVO;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/likes")
public class LikeController {
    private final LikeService likeService;//一经final永不变
    private final UserRepository userRepository;

    public LikeController(LikeService likeService,UserRepository userRepository) {
        this.likeService = likeService;
        this.userRepository=userRepository;
    }

    /**
     * 3. 添加一个辅助方法，通过 UserDetails 安全地获取 User 对象
     */
    private User getCurrentUser(UserDetails userDetails) {
        if (userDetails == null) {
            // 在需要登录的接口中，如果没登录，Spring Security会拦截，理论上不会到这里
            // 但作为健壮性代码，加上判断
            throw new IllegalStateException("需要用户认证");
        }
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + userDetails.getUsername()));
    }

    /**
     * “PathVariable 把 URL 里的值抓出来，AuthenticationPrincipal 把登录人塞进来。”
     * @PathVariable
     * 对应模板：/aricle/{articleId}
     * 花括号 {articleId} 是占位符。
     * Spring 会把 URL 路径中同名的那一段 转成方法参数。
     * 记忆：Path = 路径，Variable = 变量 → 路径变量。
     * @AuthenticationPrincipal
     * 作用：把当前已登录用户（Spring Security 中的 UserDetails 实现）直接注入到参数里。
     * 相当于帮你省掉 SecurityContextHolder.getContext().getAuthentication().getPrincipal() 这一长串。
     * 记忆：Authentication = 认证，Principal = 当事人 → “认证当事人”。*/
    @PostMapping("/article/{articleId}")
    public LikeStatusVO likeOrUnlikeArticle(
            @PathVariable Long articleId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        User currentUser = getCurrentUser(userDetails);
        likeService.likeOrUnlikeArticle(currentUser.getId(),articleId);

        return likeService.getArticleLikeStatus(currentUser.getId(),articleId);
    }


    /**
     * 新增：获取文章的点赞状态 (GET请求)
     * 这个接口用于页面加载时，获取文章的初始点赞信息
     */
    @GetMapping("/article/{articleId}/status")
    public LikeStatusVO getArticleLikeStatus(
            @PathVariable Long articleId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        // 如果用户未登录，userDetails会是null
        long userId = (userDetails != null) ? getCurrentUser(userDetails).getId() : -1L; // 未登录用户ID设为-1
        return likeService.getArticleLikeStatus(userId, articleId);
    }


}
