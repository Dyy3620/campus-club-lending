package com.campus.club.service;

import com.campus.club.common.AuthContext;
import com.campus.club.common.BizException;
import com.campus.club.dto.LoginRequest;
import com.campus.club.dto.RegisterRequest;
import com.campus.club.entity.User;
import com.campus.club.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterRequest form) {
        if (!form.password().equals(form.confirmPassword())) {
            throw new BizException("两次输入的密码不一致");
        }
        String username = form.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new BizException("账号「" + username + "」已被注册，请更换");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(form.password()));
        user.setRealName(form.realName().trim());
        user.setPhone(form.phone().trim());
        user.setRole("USER");
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User login(LoginRequest form) {
        User user = userRepository.findByUsername(form.username().trim())
                .orElseThrow(() -> new BizException("账号或密码错误"));
        if (!passwordEncoder.matches(form.password(), user.getPassword())) {
            throw new BizException("账号或密码错误");
        }
        return user;
    }

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BizException("用户不存在"));
    }

    @Transactional(readOnly = true)
    public User currentUser() {
        return getById(AuthContext.requireUser().id());
    }
}
