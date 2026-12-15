package com.campus.club.controller;

import com.campus.club.common.ApiResponse;
import com.campus.club.common.PageResult;
import com.campus.club.dto.BorrowRequestVO;
import com.campus.club.dto.ReviewRequest;
import com.campus.club.entity.BorrowStatus;
import com.campus.club.service.BorrowService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/borrow-requests")
public class AdminBorrowController {

    private final BorrowService borrowService;

    public AdminBorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @GetMapping
    public ApiResponse<PageResult<BorrowRequestVO>> list(
            @RequestParam(required = false) BorrowStatus status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "8") int size) {
        return ApiResponse.ok(borrowService.adminSearch(status, keyword, page, size));
    }

    @PutMapping("/{id}/review")
    public ApiResponse<BorrowRequestVO> review(@PathVariable Long id,
                                               @Valid @RequestBody ReviewRequest request) {
        return ApiResponse.ok(borrowService.review(id, request));
    }

    @PutMapping("/{id}/pickup")
    public ApiResponse<BorrowRequestVO> pickup(@PathVariable Long id) {
        return ApiResponse.ok(borrowService.pickup(id));
    }

    @PutMapping("/{id}/return")
    public ApiResponse<BorrowRequestVO> returnEquipment(@PathVariable Long id) {
        return ApiResponse.ok(borrowService.returnEquipment(id));
    }
}
