package com.inspection.service;

import com.inspection.entity.InspectionTask;
import com.inspection.entity.Part;
import com.inspection.entity.Personnel;
import com.inspection.entity.WorkOrder;
import com.inspection.enums.DeviceStatus;
import com.inspection.enums.RiskLevel;
import com.inspection.enums.WorkOrderStatus;
import com.inspection.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class WorkOrderService {
    @Autowired
    private InMemoryStorage storage;
    @Autowired
    private PersonnelService personnelService;
    @Autowired
    private DeviceService deviceService;

    public WorkOrder createWorkOrder(WorkOrder workOrder) {
        workOrder.setId(UUID.randomUUID().toString());
        workOrder.setCreateTime(LocalDateTime.now());
        storage.workOrders.put(workOrder.getId(), workOrder);
        
        deviceService.updateDeviceStatus(workOrder.getDeviceId(), DeviceStatus.LOCKED);
        
        return workOrder;
    }

    public void createWorkOrderFromTask(InspectionTask task) {
        WorkOrder workOrder = new WorkOrder();
        workOrder.setTaskId(task.getId());
        workOrder.setDeviceId(task.getDeviceId());
        workOrder.setDeviceName(task.getDeviceName());
        workOrder.setRiskLevel(task.getRiskLevel());
        workOrder.setProblemDescription(task.getAbnormalDescription());
        workOrder.setRequiredParts(Arrays.asList("常规备件"));
        
        workOrder.setPartsSufficient(checkPartsSufficient(workOrder.getRequiredParts()));
        
        List<Personnel> repairers = personnelService.getPersonnelBySkill("维修");
        if (!repairers.isEmpty()) {
            workOrder.setRepairerId(repairers.get(0).getId());
            workOrder.setRepairerName(repairers.get(0).getName());
        }
        
        if (task.getRiskLevel() == RiskLevel.HIGH) {
            workOrder.setStatus(WorkOrderStatus.PENDING_APPROVAL);
            List<Personnel> supervisors = personnelService.getSupervisors();
            if (!supervisors.isEmpty()) {
                workOrder.setApproverId(supervisors.get(0).getId());
                workOrder.setApproverName(supervisors.get(0).getName());
            }
        } else {
            workOrder.setStatus(workOrder.getPartsSufficient() ? WorkOrderStatus.APPROVED : WorkOrderStatus.WAITING_PARTS);
        }
        
        createWorkOrder(workOrder);
        
        storage.notifications.add("设备[" + task.getDeviceName() + "]巡检异常，已生成维修工单");
    }

    private Boolean checkPartsSufficient(List<String> requiredParts) {
        if (requiredParts == null || requiredParts.isEmpty()) return true;
        
        for (String partName : requiredParts) {
            Part part = storage.parts.values().stream()
                    .filter(p -> p.getName().contains(partName) || partName.contains(p.getName()))
                    .findFirst()
                    .orElse(null);
            if (part == null || part.getQuantity() < 1) {
                return false;
            }
        }
        return true;
    }

    public List<WorkOrder> getAllWorkOrders() {
        return new ArrayList<>(storage.workOrders.values());
    }

    public WorkOrder getWorkOrderById(String id) {
        return storage.workOrders.get(id);
    }

    public WorkOrder updateWorkOrder(WorkOrder workOrder) {
        storage.workOrders.put(workOrder.getId(), workOrder);
        return workOrder;
    }

    public void approveWorkOrder(String workOrderId, String approvalOpinion, Boolean approved) {
        WorkOrder workOrder = storage.workOrders.get(workOrderId);
        if (workOrder != null) {
            workOrder.setApprovalOpinion(approvalOpinion);
            List<Personnel> supervisors = personnelService.getSupervisors();
            if (!supervisors.isEmpty()) {
                workOrder.setApproverId(supervisors.get(0).getId());
                workOrder.setApproverName(supervisors.get(0).getName());
            }
            if (Boolean.TRUE.equals(approved)) {
                workOrder.setStatus(workOrder.getPartsSufficient() ? WorkOrderStatus.IN_REPAIR : WorkOrderStatus.WAITING_PARTS);
                deviceService.updateDeviceStatus(workOrder.getDeviceId(), DeviceStatus.IN_REPAIR);
                storage.notifications.add("工单审批通过：设备[" + workOrder.getDeviceName() + "]已进入维修状态");
            } else {
                workOrder.setStatus(WorkOrderStatus.REJECTED);
                deviceService.updateDeviceStatus(workOrder.getDeviceId(), DeviceStatus.NORMAL);
                storage.notifications.add("工单审批拒绝：设备[" + workOrder.getDeviceName() + "]状态已恢复正常");
            }
        }
    }

    public void completeWorkOrder(String workOrderId, String solution) {
        WorkOrder workOrder = storage.workOrders.get(workOrderId);
        if (workOrder != null) {
            workOrder.setStatus(WorkOrderStatus.COMPLETED);
            workOrder.setSolution(solution);
            workOrder.setCompleteTime(LocalDateTime.now());
            
            deviceService.updateDeviceStatus(workOrder.getDeviceId(), DeviceStatus.NORMAL);
            deviceService.resetAbnormalCount(workOrder.getDeviceId());
            
            storage.notifications.add("设备[" + workOrder.getDeviceName() + "]维修完成");
        }
    }

    public void updatePartsStatus(String workOrderId, Boolean partsSufficient) {
        WorkOrder workOrder = storage.workOrders.get(workOrderId);
        if (workOrder != null) {
            workOrder.setPartsSufficient(partsSufficient);
            if (partsSufficient && workOrder.getStatus() == WorkOrderStatus.WAITING_PARTS) {
                workOrder.setStatus(WorkOrderStatus.IN_REPAIR);
            } else if (!partsSufficient && workOrder.getStatus() == WorkOrderStatus.IN_REPAIR) {
                workOrder.setStatus(WorkOrderStatus.WAITING_PARTS);
            }
        }
    }

    public List<WorkOrder> getWorkOrdersByStatus(WorkOrderStatus status) {
        return storage.workOrders.values().stream()
                .filter(w -> w.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<WorkOrder> getPendingApprovalWorkOrders() {
        return storage.workOrders.values().stream()
                .filter(w -> w.getStatus() == WorkOrderStatus.PENDING_APPROVAL)
                .collect(Collectors.toList());
    }
}