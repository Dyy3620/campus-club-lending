package com.campus.club.entity;

public enum BorrowStatus {
    PENDING("待审核"),
    APPROVED("待领用"),
    REJECTED("已拒绝"),
    BORROWED("借用中"),
    RETURNED("已归还"),
    CANCELLED("已取消");

    private final String label;

    BorrowStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public String getCode() {
        return name();
    }

    public boolean isActive() {
        return this == PENDING || this == APPROVED || this == BORROWED;
    }
}
