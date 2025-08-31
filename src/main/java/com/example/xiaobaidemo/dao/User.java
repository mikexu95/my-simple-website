package com.example.xiaobaidemo.dao;

import com.example.xiaobaidemo.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jdk.jfr.DataAmount;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "t_user")
/*四个lombok注解*/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User implements UserDetails{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String username;
    @Column(nullable = false)
    private String password;
    @Enumerated(EnumType.STRING)  // 存储枚举的名称（如"ADMIN"）而不是序号
    @Column(nullable = false)     // 确保所有用户都有角色
    private Role role;
    /**
     * 1. mappedBy = "author"
     * 作用：指定这个“一对多”关系由 Article 类的 author 字段（@ManyToOne）来维护。
     * 数据库表现：外键（user_id）存储在 t_article 表中，而不是 User 表。
     * 为什么需要：避免生成多余的中间表，直接使用 Article 表的 user_id 作为外键。
     * 2. cascade = CascadeType.ALL
     * 作用：级联操作，表示对 User 的操作会自动影响到关联的 Article。
     * 具体行为：
     * 保存 User 时，会自动保存它的所有 articles（PERSIST）。
     * 删除 User 时，会自动删除它的所有 articles（REMOVE）。
     * 更新 User 时，会自动更新关联的 articles（MERGE）。
     * 等等（ALL 包含所有级联操作）。
     * 适用场景：例如删除用户时，自动清理他的所有文章，避免数据库残留数据。
     * 3. orphanRemoval = true
     * 作用：当某个 Article 不再属于这个 User（即被移出 articles 列表）时，自动删除该 Article。*/
    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true)
    //@JsonManagedReference // 表示这是"主"引用
    @JsonIgnore // 忽略此属性的序列化
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})

    private List<Article> articles = new ArrayList<>();

    //UserDetail 接口方法实现
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities(){
        return List.of(new SimpleGrantedAuthority("ROLE_"+role.name()));
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

}
