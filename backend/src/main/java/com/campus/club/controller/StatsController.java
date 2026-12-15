package com.campus.club.controller;

import com.campus.club.common.ApiResponse;
import com.campus.club.dto.StatsVO;
import com.campus.club.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/overview")
    public ApiResponse<StatsVO> overview() {
        return ApiResponse.ok(statsService.overview());
    }
}
