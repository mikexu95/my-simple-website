package com.example.xiaobaidemo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Data
@Slf4j
@Builder
public class ProfileUpdateRequest {
    @NotBlank(message="当前密码不能为空")
    private String currentPassword;
    @Size(min=4,max=10,message="用户名长度在4-10字符之间")
    @Pattern(regexp="^[a-zA-Z0-9_]+$",message = "用户名只能包含字母数字下划线美元符号")//^ - 表示字符串的开始位置+ - 表示前面的字符集合可以出现1次或多次$ - 表示字符串的结束位置
    private String newUsername;
    @Size(min=4,max=20,message="用户名长度在4-20字符之间")
    //@Pattern(regexp="^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).+$",message = "密码必须包含大小写字母和数字")//?_至少包含一个或者多个
    private String newPassword;
}
