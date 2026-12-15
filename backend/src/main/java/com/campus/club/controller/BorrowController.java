package com.campus.club.controller;

import com.campus.club.common.ApiResponse;
import com.campus.club.common.PageResult;
import com.campus.club.dto.BorrowRequestCreate;
import com.campus.club.dto.BorrowRequestVO;
import com.campus.club.entity.BorrowStatus;
import com.campus.club.service.BorrowService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/borrow-requests")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @PostMapping
    public ApiResponse<BorrowRequestVO> create(@Valid @RequestBody BorrowRequestCreate request) {
        return ApiResponse.ok(borrowService.create(request));
    }

    @GetMapping("/my")
    public ApiResponse<PageResult<BorrowRequestVO>> my(
            @RequestParam(required = false) BorrowStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "8") int size) {
        return ApiResponse.ok(borrowService.myRequests(status, page, size));
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<BorrowRequestVO> cancel(@PathVariable Long id) {
        return ApiResponse.ok(borrowService.cancel(id));
    }
}
