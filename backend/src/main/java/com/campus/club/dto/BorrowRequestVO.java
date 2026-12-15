package com.campus.club.dto;

import com.campus.club.entity.BorrowRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public record BorrowRequestVO(
        Long id,
        Long equipmentId,
        String equipmentName,
        String categoryName,
        String categoryIcon,
        Long applicantId,
        String applicantName,
        String applicantUsername,
        String applicantPhone,
        Integer quantity,
        String purpose,
        LocalDate dueDate,
        String status,
        String statusLabel,
        boolean overdue,
        long overdueDays,
        LocalDateTime createdAt,
        LocalDateTime reviewedAt,
        LocalDateTime borrowedAt,
        LocalDateTime returnedAt,
        String reviewerName,
        String reviewRemark) {

    public static BorrowRequestVO from(BorrowRequest r, LocalDate today) {
        boolean overdue = r.isOverdue(today);
        long overdueDays = overdue ? ChronoUnit.DAYS.between(r.getDueDate(), today) : 0;
        return new BorrowRequestVO(
                r.getId(),
                r.getEquipment().getId(),
                r.getEquipment().getName(),
                r.getEquipment().getCategory() == null ? "未分类" : r.getEquipment().getCategory().getName(),
                r.getEquipment().getCategory() == null ? "📦" : r.getEquipment().getCategory().getIcon(),
                r.getApplicant().getId(),
                r.getApplicant().getRealName(),
                r.getApplicant().getUsername(),
                r.getApplicant().getPhone(),
                r.getQuantity(),
                r.getPurpose(),
                r.getDueDate(),
                r.getStatus().name(),
                r.getStatus().getLabel(),
                overdue,
                overdueDays,
                r.getCreatedAt(),
                r.getReviewedAt(),
                r.getBorrowedAt(),
                r.getReturnedAt(),
                r.getReviewer() == null ? null : r.getReviewer().getRealName(),
                r.getReviewRemark());
    }
}
