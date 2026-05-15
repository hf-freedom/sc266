package com.inspection.enums;

public enum DeviceStatus {
    NORMAL("正常"),
    ABNORMAL("异常"),
    IN_REPAIR("维修中"),
    LOCKED("锁定");

    private String description;

    DeviceStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}