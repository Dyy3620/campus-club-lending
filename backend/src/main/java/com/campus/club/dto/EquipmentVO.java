package com.campus.club.dto;

import com.campus.club.entity.Equipment;

import java.time.LocalDateTime;

public record EquipmentVO(
        Long id,
        String name,
        Long categoryId,
        String categoryName,
        String categoryIcon,
        String description,
        String location,
        Integer totalStock,
        Integer availableStock,
        Integer reservedStock,
        String status,
        String statusLabel,
        boolean available,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static EquipmentVO from(Equipment e) {
        int total = e.getTotalStock() == null ? 0 : e.getTotalStock();
        int available = e.getAvailableStock() == null ? 0 : e.getAvailableStock();
        return new EquipmentVO(
                e.getId(),
                e.getName(),
                e.getCategory() == null ? null : e.getCategory().getId(),
                e.getCategory() == null ? "未分类" : e.getCategory().getName(),
                e.getCategory() == null ? "📦" : e.getCategory().getIcon(),
                e.getDescription(),
                e.getLocation(),
                total,
                available,
                Math.max(0, total - available),
                e.getStatus().name(),
                e.getStatus().getLabel(),
                e.isAvailable(),
                e.getCreatedAt(),
                e.getUpdatedAt());
    }
}
