package com.campus.club.controller;

import com.campus.club.common.ApiResponse;
import com.campus.club.common.PageResult;
import com.campus.club.dto.EquipmentRequest;
import com.campus.club.dto.EquipmentVO;
import com.campus.club.entity.EquipmentStatus;
import com.campus.club.service.EquipmentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/equipment")
public class AdminEquipmentController {

    private final EquipmentService equipmentService;

    public AdminEquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping
    public ApiResponse<PageResult<EquipmentVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) EquipmentStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "8") int size) {
        return ApiResponse.ok(equipmentService.search(keyword, categoryId, status, false, page, size));
    }

    @PostMapping
    public ApiResponse<EquipmentVO> create(@Valid @RequestBody EquipmentRequest request) {
        return ApiResponse.ok(equipmentService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<EquipmentVO> update(@PathVariable Long id, @Valid @RequestBody EquipmentRequest request) {
        return ApiResponse.ok(equipmentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        equipmentService.delete(id);
        return ApiResponse.ok();
    }
}
