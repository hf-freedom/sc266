package com.inspection.controller;

import com.inspection.entity.InspectionTask;
import com.inspection.service.InspectionTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "http://localhost:3003")
public class InspectionTaskController {
    @Autowired
    private InspectionTaskService inspectionTaskService;

    @PostMapping
    public InspectionTask createTask(@RequestBody InspectionTask task) {
        return inspectionTaskService.createTask(task);
    }

    @GetMapping
    public List<InspectionTask> getAllTasks() {
        return inspectionTaskService.getAllTasks();
    }

    @GetMapping("/{id}")
    public InspectionTask getTaskById(@PathVariable String id) {
        return inspectionTaskService.getTaskById(id);
    }

    @PutMapping
    public InspectionTask updateTask(@RequestBody InspectionTask task) {
        return inspectionTaskService.updateTask(task);
    }

    @PostMapping("/{id}/complete")
    public void completeTask(@PathVariable String id, @RequestBody Map<String, Object> params) {
        Boolean isAbnormal = (Boolean) params.get("isAbnormal");
        String description = (String) params.get("abnormalDescription");
        inspectionTaskService.completeTask(id, isAbnormal, description);
    }

    @GetMapping("/overdue")
    public List<InspectionTask> getOverdueTasks() {
        return inspectionTaskService.getOverdueTasks();
    }

    @PostMapping("/generate")
    public void generateTasks() {
        inspectionTaskService.generateDailyTasks();
    }
}