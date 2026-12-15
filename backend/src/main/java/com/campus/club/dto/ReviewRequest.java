package com.campus.club.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @NotNull(message = "请选择审核结果") Boolean approve,
        @Size(max = 300, message = "审核意见不能超过 300 个字符") String remark) {
}
