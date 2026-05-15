package com.inspection.service;

import com.inspection.entity.InspectionPlan;
import com.inspection.entity.InspectionTask;
import com.inspection.entity.Personnel;
import com.inspection.enums.TaskStatus;
import com.inspection.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class InspectionTaskService {
    @Autowired
    private InMemoryStorage storage;
    @Autowired
    private InspectionPlanService planService;
    @Autowired
    private PersonnelService personnelService;
    @Autowired
    private WorkOrderService workOrderService;
    @Autowired
    private DeviceService deviceService;

    public InspectionTask createTask(InspectionTask task) {
        task.setId(UUID.randomUUID().toString());
        task.setStatus(TaskStatus.PENDING);
        task.setCreateTime(LocalDateTime.now());
        task.setUpdateTime(LocalDateTime.now());
        storage.inspectionTasks.put(task.getId(), task);
        return task;
    }

    public void generateDailyTasks() {
        planService.generatePlansForAllDevices();
        
        int taskCount = 0;
        List<InspectionPlan> allPlans = planService.getAllPlans();
        for (InspectionPlan plan : allPlans) {
            boolean taskExists = storage.inspectionTasks.values().stream()
                    .anyMatch(t -> t.getPlanId().equals(plan.getId()) 
                            && t.getPlanTime().toLocalDate().equals(LocalDateTime.now().toLocalDate()));
            
            if (!taskExists) {
                InspectionTask task = new InspectionTask();
                task.setPlanId(plan.getId());
                task.setDeviceId(plan.getDeviceId());
                task.setDeviceName(plan.getDeviceName());
                task.setDeviceType(plan.getDeviceType());
                task.setArea(plan.getArea());
                task.setRiskLevel(plan.getRiskLevel());
                task.setPlanTime(LocalDateTime.now());
                
                Personnel assignedPersonnel = findMatchingPersonnel(plan.getRequiredSkills());
                if (assignedPersonnel != null) {
                    task.setInspectorId(assignedPersonnel.getId());
                    task.setInspectorName(assignedPersonnel.getName());
                }
                
                createTask(task);
                planService.updateNextInspectionTime(plan.getId());
                taskCount++;
            }
        }
        
        if (taskCount > 0) {
            storage.notifications.add("已为您生成 " + taskCount + " 条巡检任务，请及时处理");
        }
    }

    private Personnel findMatchingPersonnel(List<String> requiredSkills) {
        if (requiredSkills == null || requiredSkills.isEmpty()) {
            List<Personnel> all = personnelService.getAllPersonnel();
            return all.isEmpty() ? null : all.get(0);
        }
        
        for (String skill : requiredSkills) {
            List<Personnel> matching = personnelService.getPersonnelBySkill(skill);
            if (!matching.isEmpty()) {
                return matching.get(0);
            }
        }
        
        List<Personnel> all = personnelService.getAllPersonnel();
        return all.isEmpty() ? null : all.get(0);
    }

    public List<InspectionTask> getAllTasks() {
        return new ArrayList<>(storage.inspectionTasks.values());
    }

    public InspectionTask getTaskById(String id) {
        return storage.inspectionTasks.get(id);
    }

    public InspectionTask updateTask(InspectionTask task) {
        task.setUpdateTime(LocalDateTime.now());
        storage.inspectionTasks.put(task.getId(), task);
        return task;
    }

    public void completeTask(String taskId, Boolean isAbnormal, String abnormalDescription) {
        InspectionTask task = storage.inspectionTasks.get(taskId);
        if (task != null) {
            task.setStatus(TaskStatus.COMPLETED);
            task.setIsAbnormal(isAbnormal);
            task.setAbnormalDescription(abnormalDescription);
            task.setActualTime(LocalDateTime.now());
            task.setUpdateTime(LocalDateTime.now());
            
            if (Boolean.TRUE.equals(isAbnormal)) {
                deviceService.incrementAbnormalCount(task.getDeviceId());
                workOrderService.createWorkOrderFromTask(task);
            } else {
                deviceService.resetAbnormalCount(task.getDeviceId());
            }
        }
    }

    public List<InspectionTask> getOverdueTasks() {
        LocalDateTime now = LocalDateTime.now();
        return storage.inspectionTasks.values().stream()
                .filter(t -> t.getStatus() == TaskStatus.PENDING 
                        && t.getPlanTime() != null 
                        && t.getPlanTime().plusHours(24).isBefore(now))
                .peek(t -> t.setStatus(TaskStatus.OVERDUE))
                .collect(Collectors.toList());
    }

    public List<InspectionTask> getTasksByInspector(String inspectorId) {
        return storage.inspectionTasks.values().stream()
                .filter(t -> inspectorId.equals(t.getInspectorId()))
                .collect(Collectors.toList());
    }
}