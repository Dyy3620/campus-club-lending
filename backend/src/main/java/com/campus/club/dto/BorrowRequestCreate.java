package com.campus.club.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record BorrowRequestCreate(
        @NotNull(message = "请选择要借用的物资")
        Long equipmentId,

        @NotNull(message = "请输入借用数量")
        @Min(value = 1, message = "借用数量至少为 1")
        Integer quantity,

        @NotNull(message = "请选择归还日期")
        @FutureOrPresent(message = "归还日期不能早于今天")
        LocalDate dueDate,

        @NotBlank(message = "请填写借用用途")
        @Size(max = 300, message = "借用用途不能超过 300 个字符")
        String purpose) {
}
