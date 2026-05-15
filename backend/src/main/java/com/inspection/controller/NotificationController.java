package com.inspection.controller;

import com.inspection.service.ScheduledTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:3003")
public class NotificationController {
    @Autowired
    private ScheduledTaskService scheduledTaskService;

    @GetMapping
    public List<String> getNotifications() {
        return scheduledTaskService.getNotifications();
    }

    @DeleteMapping
    public void clearNotifications() {
        scheduledTaskService.clearNotifications();
    }
}