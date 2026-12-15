package com.campus.club.controller;

import com.campus.club.common.ApiResponse;
import com.campus.club.common.JwtService;
import com.campus.club.dto.AuthResponse;
import com.campus.club.dto.LoginRequest;
import com.campus.club.dto.RegisterRequest;
import com.campus.club.dto.UserVO;
import com.campus.club.entity.User;
import com.campus.club.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.login(request);
        return ApiResponse.ok(new AuthResponse(jwtService.createToken(user), UserVO.from(user)));
    }

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request);
        return ApiResponse.ok(new AuthResponse(jwtService.createToken(user), UserVO.from(user)));
    }

    @GetMapping("/me")
    public ApiResponse<UserVO> me() {
        return ApiResponse.ok(UserVO.from(userService.currentUser()));
    }
}
