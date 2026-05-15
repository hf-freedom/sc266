package com.inspection.enums;

public enum WorkOrderStatus {
    PENDING_APPROVAL("待审批"),
    APPROVED("已批准"),
    WAITING_PARTS("待备件"),
    IN_REPAIR("维修中"),
    COMPLETED("已完成"),
    REJECTED("已拒绝");

    private String description;

    WorkOrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}