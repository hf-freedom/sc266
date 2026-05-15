package com.inspection.enums;

public enum TaskStatus {
    PENDING("待执行"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成"),
    OVERDUE("逾期");

    private String description;

    TaskStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}