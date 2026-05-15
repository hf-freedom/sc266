package com.inspection.entity;

import com.inspection.enums.RiskLevel;
import com.inspection.enums.WorkOrderStatus;

import java.time.LocalDateTime;
import java.util.List;

public class WorkOrder {
    private String id;
    private String taskId;
    private String deviceId;
    private String deviceName;
    private RiskLevel riskLevel;
    private String repairerId;
    private String repairerName;
    private WorkOrderStatus status;
    private String problemDescription;
    private String solution;
    private List<String> requiredParts;
    private Boolean partsSufficient;
    private String approverId;
    private String approverName;
    private String approvalOpinion;
    private LocalDateTime createTime;
    private LocalDateTime completeTime;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public String getRepairerId() { return repairerId; }
    public void setRepairerId(String repairerId) { this.repairerId = repairerId; }
    public String getRepairerName() { return repairerName; }
    public void setRepairerName(String repairerName) { this.repairerName = repairerName; }
    public WorkOrderStatus getStatus() { return status; }
    public void setStatus(WorkOrderStatus status) { this.status = status; }
    public String getProblemDescription() { return problemDescription; }
    public void setProblemDescription(String problemDescription) { this.problemDescription = problemDescription; }
    public String getSolution() { return solution; }
    public void setSolution(String solution) { this.solution = solution; }
    public List<String> getRequiredParts() { return requiredParts; }
    public void setRequiredParts(List<String> requiredParts) { this.requiredParts = requiredParts; }
    public Boolean getPartsSufficient() { return partsSufficient; }
    public void setPartsSufficient(Boolean partsSufficient) { this.partsSufficient = partsSufficient; }
    public String getApproverId() { return approverId; }
    public void setApproverId(String approverId) { this.approverId = approverId; }
    public String getApproverName() { return approverName; }
    public void setApproverName(String approverName) { this.approverName = approverName; }
    public String getApprovalOpinion() { return approvalOpinion; }
    public void setApprovalOpinion(String approvalOpinion) { this.approvalOpinion = approvalOpinion; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getCompleteTime() { return completeTime; }
    public void setCompleteTime(LocalDateTime completeTime) { this.completeTime = completeTime; }
}