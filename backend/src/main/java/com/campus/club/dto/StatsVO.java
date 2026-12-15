package com.campus.club.dto;

import java.util.List;

public class StatsVO {

    private long totalEquipment;
    private long totalStock;
    private long availableStock;
    private long totalUsers;
    private long totalRequests;
    private long pendingCount;
    private long approvedCount;
    private long rejectedCount;
    private long borrowedCount;
    private long returnedCount;
    private long cancelledCount;
    private long overdueCount;
    private List<NameValue> categoryStats = List.of();
    private List<NameValue> statusStats = List.of();
    private List<MonthValue> monthlyStats = List.of();
    private List<NameValue> topEquipment = List.of();

    public long getTotalEquipment() {
        return totalEquipment;
    }

    public void setTotalEquipment(long totalEquipment) {
        this.totalEquipment = totalEquipment;
    }

    public long getTotalStock() {
        return totalStock;
    }

    public void setTotalStock(long totalStock) {
        this.totalStock = totalStock;
    }

    public long getAvailableStock() {
        return availableStock;
    }

    public void setAvailableStock(long availableStock) {
        this.availableStock = availableStock;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalRequests() {
        return totalRequests;
    }

    public void setTotalRequests(long totalRequests) {
        this.totalRequests = totalRequests;
    }

    public long getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(long pendingCount) {
        this.pendingCount = pendingCount;
    }

    public long getApprovedCount() {
        return approvedCount;
    }

    public void setApprovedCount(long approvedCount) {
        this.approvedCount = approvedCount;
    }

    public long getRejectedCount() {
        return rejectedCount;
    }

    public void setRejectedCount(long rejectedCount) {
        this.rejectedCount = rejectedCount;
    }

    public long getBorrowedCount() {
        return borrowedCount;
    }

    public void setBorrowedCount(long borrowedCount) {
        this.borrowedCount = borrowedCount;
    }

    public long getReturnedCount() {
        return returnedCount;
    }

    public void setReturnedCount(long returnedCount) {
        this.returnedCount = returnedCount;
    }

    public long getCancelledCount() {
        return cancelledCount;
    }

    public void setCancelledCount(long cancelledCount) {
        this.cancelledCount = cancelledCount;
    }

    public long getOverdueCount() {
        return overdueCount;
    }

    public void setOverdueCount(long overdueCount) {
        this.overdueCount = overdueCount;
    }

    public List<NameValue> getCategoryStats() {
        return categoryStats;
    }

    public void setCategoryStats(List<NameValue> categoryStats) {
        this.categoryStats = categoryStats;
    }

    public List<NameValue> getStatusStats() {
        return statusStats;
    }

    public void setStatusStats(List<NameValue> statusStats) {
        this.statusStats = statusStats;
    }

    public List<MonthValue> getMonthlyStats() {
        return monthlyStats;
    }

    public void setMonthlyStats(List<MonthValue> monthlyStats) {
        this.monthlyStats = monthlyStats;
    }

    public List<NameValue> getTopEquipment() {
        return topEquipment;
    }

    public void setTopEquipment(List<NameValue> topEquipment) {
        this.topEquipment = topEquipment;
    }

    public record NameValue(String name, long value) {
    }

    public record MonthValue(String month, long count) {
    }
}
