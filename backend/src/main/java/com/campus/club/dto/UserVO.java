package com.campus.club.dto;

import com.campus.club.entity.User;

public record UserVO(Long id, String username, String realName, String phone, String role, String roleLabel) {

    public static UserVO from(User user) {
        return new UserVO(user.getId(), user.getUsername(), user.getRealName(), user.getPhone(),
                user.getRole(), user.getRoleLabel());
    }
}
