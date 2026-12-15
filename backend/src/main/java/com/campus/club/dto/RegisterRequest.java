package com.campus.club.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "请输入账号")
        @Pattern(regexp = "^[a-zA-Z0-9_]{3,20}$", message = "账号需为 3-20 位字母、数字或下划线")
        String username,

        @NotBlank(message = "请输入密码")
        @Size(min = 6, max = 32, message = "密码长度需为 6-32 位")
        String password,

        @NotBlank(message = "请再次输入密码")
        String confirmPassword,

        @NotBlank(message = "请输入真实姓名")
        @Size(max = 20, message = "姓名不能超过 20 个字符")
        String realName,

        @NotBlank(message = "请输入手机号")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号")
        String phone) {
}
