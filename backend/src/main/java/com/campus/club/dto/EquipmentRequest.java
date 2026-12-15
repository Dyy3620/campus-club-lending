package com.campus.club.dto;

import com.campus.club.entity.EquipmentStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EquipmentRequest(
        @NotBlank(message = "请输入物资名称")
        @Size(max = 80, message = "物资名称不能超过 80 个字符")
        String name,

        @NotNull(message = "请选择物资分类")
        Long categoryId,

        @Size(max = 1000, message = "描述不能超过 1000 个字符")
        String description,

        @NotBlank(message = "请输入存放地点")
        @Size(max = 120, message = "存放地点不能超过 120 个字符")
        String location,

        @NotNull(message = "请输入库存总数")
        @Min(value = 1, message = "库存总数至少为 1")
        Integer totalStock,

        EquipmentStatus status) {
}
