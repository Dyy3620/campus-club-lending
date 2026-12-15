package com.campus.club.entity;

public enum EquipmentStatus {
    AVAILABLE("可借用"),
    MAINTENANCE("维护中"),
    RETIRED("已停用");

    private final String label;

    EquipmentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public String getCode() {
        return name();
    }
}
