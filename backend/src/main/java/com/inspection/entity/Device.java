package com.inspection.entity;

import com.inspection.enums.DeviceStatus;
import com.inspection.enums.RiskLevel;

import java.time.LocalDateTime;

public class Device {
    private String id;
    private String name;
    private String type;
    private String area;
    private RiskLevel riskLevel;
    private DeviceStatus status;
    private String description;
    private Integer consecutiveAbnormalCount;
    private Integer inspectionFrequency;
    private LocalDateTime lastInspectionTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public DeviceStatus getStatus() { return status; }
    public void setStatus(DeviceStatus status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getConsecutiveAbnormalCount() { return consecutiveAbnormalCount; }
    public void setConsecutiveAbnormalCount(Integer consecutiveAbnormalCount) { this.consecutiveAbnormalCount = consecutiveAbnormalCount; }
    public Integer getInspectionFrequency() { return inspectionFrequency; }
    public void setInspectionFrequency(Integer inspectionFrequency) { this.inspectionFrequency = inspectionFrequency; }
    public LocalDateTime getLastInspectionTime() { return lastInspectionTime; }
    public void setLastInspectionTime(LocalDateTime lastInspectionTime) { this.lastInspectionTime = lastInspectionTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}