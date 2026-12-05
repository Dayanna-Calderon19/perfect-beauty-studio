package com.perfectbeautystudio.dto;

import java.math.BigDecimal;

public class DashboardStatsDto {
    private long totalToday;
    private long confirmedToday;
    private long pendingToday;
    private int occupancyPercentage;
    private BigDecimal todayIncome;
    private long totalClients;
    private long totalServices;

    public DashboardStatsDto() {
    }

    public DashboardStatsDto(long totalToday, long confirmedToday, long pendingToday, int occupancyPercentage, BigDecimal todayIncome, long totalClients, long totalServices) {
        this.totalToday = totalToday;
        this.confirmedToday = confirmedToday;
        this.pendingToday = pendingToday;
        this.occupancyPercentage = occupancyPercentage;
        this.todayIncome = todayIncome;
        this.totalClients = totalClients;
        this.totalServices = totalServices;
    }

    public long getTotalToday() {
        return totalToday;
    }

    public void setTotalToday(long totalToday) {
        this.totalToday = totalToday;
    }

    public long getConfirmedToday() {
        return confirmedToday;
    }

    public void setConfirmedToday(long confirmedToday) {
        this.confirmedToday = confirmedToday;
    }

    public long getPendingToday() {
        return pendingToday;
    }

    public void setPendingToday(long pendingToday) {
        this.pendingToday = pendingToday;
    }

    public int getOccupancyPercentage() {
        return occupancyPercentage;
    }

    public void setOccupancyPercentage(int occupancyPercentage) {
        this.occupancyPercentage = occupancyPercentage;
    }

    public BigDecimal getTodayIncome() {
        return todayIncome;
    }

    public void setTodayIncome(BigDecimal todayIncome) {
        this.todayIncome = todayIncome;
    }

    public String getFormattedTodayIncome() {
        return "S/ " + (todayIncome != null ? todayIncome.setScale(2) : "0.00");
    }

    public long getTotalClients() {
        return totalClients;
    }

    public void setTotalClients(long totalClients) {
        this.totalClients = totalClients;
    }

    public long getTotalServices() {
        return totalServices;
    }

    public void setTotalServices(long totalServices) {
        this.totalServices = totalServices;
    }
}
