package com.example.xiaobaidemo.controller;


import com.example.xiaobaidemo.Role;
import com.example.xiaobaidemo.dao.Article;
import com.example.xiaobaidemo.dao.UserRepository;
import com.example.xiaobaidemo.dao.User;
import com.example.xiaobaidemo.dto.ArticleCacheDTO;
import com.example.xiaobaidemo.dto.PageDTO;
import com.example.xiaobaidemo.exception.ResourceNotFoundException;
import com.example.xiaobaidemo.like.LikeService;
import com.example.xiaobaidemo.like.LikeStatusVO;
import com.example.xiaobaidemo.service.ArticleService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/articles")

public class ArticleController {
    private final ArticleService articleService;
    private final UserRepository userRepository;
    private final LikeService likeService;

    public ArticleController(ArticleService articleService, UserRepository userRepository, LikeService likeService) {
        this.articleService = articleService;
        this.userRepository = userRepository;
        this.likeService = likeService;
    }

    @GetMapping//@GetMapping 如果不显式指定路径，会默认使用类级别的 @RequestMapping 路径。
    public String listArticles(Model model, Principal principal,
                               @RequestParam(name = "page", defaultValue = "1") int page,
                               @RequestParam(name = "size", defaultValue = "5") int size) {
        PageDTO<ArticleCacheDTO> articlePage = articleService.getAllArticles(
                PageRequest.of(page-1, size, Sort.by("createdAt").descending())
        );
        
        // 为每个文章添加点赞状态信息
        if (principal != null) {
            long userId = getCurrentUser(principal).getId();
            articlePage.getContent().forEach(article -> {
                LikeStatusVO likeStatus = likeService.getArticleLikeStatus(userId, article.getId());
                article.setLikeStatus(likeStatus);
            });
        }
        
        model.addAttribute("articles", articlePage.getContent());
        model.addAttribute("page",articlePage);
        model.addAttribute("isAdmin", isAdmin(principal));
        return "articles/list";
    }

    @GetMapping("/{id}")
    public String articleDetail(@PathVariable("id") Long id, Model model) {
        Article article = articleService.getArticleById(id);
        model.addAttribute("article", article);
        return "articles/detail";   // 去渲染 templates/articles/detail.html
    }

    @GetMapping("/my")
    public String listMyArticles(Model model, Principal principal,
                                 @RequestParam(name = "page", defaultValue = "1") int page,
                                 @RequestParam(name = "size", defaultValue = "5") int size) {
        User author = getCurrentUser(principal);
        Page<Article> articlePage = articleService.getUserArticles(author, page, size);
        model.addAttribute("articles", articlePage.getContent());
        model.addAttribute("page", articlePage);
        return "articles/my-list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("article", new Article());
        return "articles/create";
    }

    /**
     * ModelAttribute注解
     * 自动绑定表单数据：将 HTTP POST 请求中的表单数据（或 JSON 数据）自动映射到 Article 对象的属性上。
     * 免去手动解析：无需手动从 HttpServletRequest 或 @RequestParam 逐个字段提取数据。如果不用就如下
     *
     * @PostMapping("/create") public String createArticle(
     * @RequestParam String title,
     * @RequestParam String content,
     * Principal principal
     * ) {
     * Article article = new Article();
     * article.setTitle(title);
     * article.setContent(content);
     * // ...其他字段
     * }
     */
    @PostMapping("/create")
    public String createArticle(@ModelAttribute("article") Article article, Principal principal) {
        User author = getCurrentUser(principal);
        articleService.createArticle(article, author);
        return "redirect:/articles";
    }
    //@PostMapping("/create")
    //public String createArticle(
    //        @RequestParam String title,
    //        @RequestParam String content,
    //        Principal principal) {
    //
    //    User author = getCurrentUser(principal);
    //    Article article = new Article();
    //    article.setTitle(title);
    //    article.setContent(content);
    //    articleService.createArticle(article, author);
    //    return "redirect:/articles";
    //}

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model, Principal principal) {
        User author = getCurrentUser(principal);
        Article article = articleService.getUserArticles(author).stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("文章不存在或无权编辑"));

        model.addAttribute("article", article);
        return "articles/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateArticle(@PathVariable("id") Long id, @ModelAttribute Article article, Principal principal) {
        User author = getCurrentUser(principal);
        articleService.updateArticle(id, article, author);
        return "redirect:/articles";
    }

    /**
     * PathVariable
     * 作用：从URL路径中提取变量值
     * 工作原理：当请求URL匹配如/articles/delete/123时,123会被绑定到id参数,类型自动转换为Long
     */
    @PostMapping("/delete/{id}")
    public String deleteArticle(@PathVariable("id") Long id, Principal principal) {
        User author = getCurrentUser(principal);
        articleService.deleteArticle(id, author);
        return "redirect:/articles";
    }

    //@PostMapping("/upload/image")
    //@ResponseBody
    //public Map<String, String> uploadImage(@RequestParam("upload") MultipartFile file) throws IOException {
    //    String filename = UUID.randomUUID() + ".png";
    //    Path path = Paths.get("uploads/" + filename);
    //    Files.createDirectories(path.getParent());
    //    Files.write(path, file.getBytes());
    //    return Map.of("url", "/uploads/" + filename);
    //}不要这个接口，图片以base64内嵌到文本中，增大文本体积，写接口为了单独存入图片

    private boolean isAdmin(Principal principal) {
        if (principal == null) return false;
        User user = getCurrentUser(principal);
        return user.getRole() == Role.ADMIN;
    }

    private User getCurrentUser(Principal principal) {
        return userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("用户名不存在"));
    }


}
