package com.campus.club.controller;

import com.campus.club.common.ApiResponse;
import com.campus.club.common.PageResult;
import com.campus.club.dto.EquipmentVO;
import com.campus.club.entity.EquipmentStatus;
import com.campus.club.service.EquipmentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping
    public ApiResponse<PageResult<EquipmentVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) EquipmentStatus status,
            @RequestParam(defaultValue = "false") boolean availableOnly,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "8") int size) {
        return ApiResponse.ok(equipmentService.search(keyword, categoryId, status, availableOnly, page, size));
    }

    @GetMapping("/latest")
    public ApiResponse<List<EquipmentVO>> latest() {
        return ApiResponse.ok(equipmentService.latestAvailable());
    }

    @GetMapping("/{id}")
    public ApiResponse<EquipmentVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(equipmentService.get(id));
    }
}
