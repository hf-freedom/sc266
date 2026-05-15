package com.inspection.service;

import com.inspection.entity.InspectionTask;
import com.inspection.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ScheduledTaskService {
    @Autowired
    private InspectionTaskService inspectionTaskService;
    @Autowired
    private InspectionPlanService inspectionPlanService;
    @Autowired
    private InMemoryStorage storage;

    @Scheduled(cron = "0 0 8 * * ?")
    public void generateDailyInspectionTasks() {
        inspectionPlanService.generatePlansForAllDevices();
        inspectionTaskService.generateDailyTasks();
        storage.notifications.add("系统已自动生成今日巡检任务");
    }

    @Scheduled(cron = "0 0 9 * * ?")
    public void checkOverdueTasks() {
        List<InspectionTask> overdueTasks = inspectionTaskService.getOverdueTasks();
        if (!overdueTasks.isEmpty()) {
            storage.notifications.add("发现" + overdueTasks.size() + "个逾期巡检任务，请及时处理");
        }
    }

    public List<String> getNotifications() {
        List<InspectionTask> overdueTasks = inspectionTaskService.getOverdueTasks();
        if (!overdueTasks.isEmpty()) {
            boolean alreadyNotified = storage.notifications.stream()
                    .anyMatch(n -> n.contains("逾期巡检任务"));
            if (!alreadyNotified) {
                storage.notifications.add("发现" + overdueTasks.size() + "个逾期巡检任务，请及时处理");
            }
        }
        return new ArrayList<>(storage.notifications);
    }

    public void clearNotifications() {
        storage.notifications.clear();
    }
}