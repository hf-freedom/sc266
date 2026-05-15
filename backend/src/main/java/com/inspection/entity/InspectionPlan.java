package com.inspection.entity;

import com.inspection.enums.RiskLevel;

import java.time.LocalDateTime;
import java.util.List;

public class InspectionPlan {
    private String id;
    private String deviceId;
    private String deviceName;
    private String deviceType;
    private String area;
    private RiskLevel riskLevel;
    private Integer frequency;
    private List<String> requiredSkills;
    private LocalDateTime nextInspectionTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) { this.deviceType = deviceType; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public Integer getFrequency() { return frequency; }
    public void setFrequency(Integer frequency) { this.frequency = frequency; }
    public List<String> getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(List<String> requiredSkills) { this.requiredSkills = requiredSkills; }
    public LocalDateTime getNextInspectionTime() { return nextInspectionTime; }
    public void setNextInspectionTime(LocalDateTime nextInspectionTime) { this.nextInspectionTime = nextInspectionTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}