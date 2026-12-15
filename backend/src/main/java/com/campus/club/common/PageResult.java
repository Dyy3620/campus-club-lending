package com.campus.club.common;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageResult<T>(List<T> items, long total, int page, int size, int pages) {

    public static <T> PageResult<T> of(List<T> items, Page<?> page) {
        return new PageResult<>(items, page.getTotalElements(), page.getNumber() + 1,
                page.getSize(), page.getTotalPages());
    }
}
