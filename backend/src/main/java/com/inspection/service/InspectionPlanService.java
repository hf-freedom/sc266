package com.inspection.service;

import com.inspection.entity.Device;
import com.inspection.entity.InspectionPlan;
import com.inspection.enums.RiskLevel;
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
public class InspectionPlanService {
    @Autowired
    private InMemoryStorage storage;
    @Autowired
    private DeviceService deviceService;

    public InspectionPlan createPlan(InspectionPlan plan) {
        plan.setId(UUID.randomUUID().toString());
        plan.setCreateTime(LocalDateTime.now());
        plan.setUpdateTime(LocalDateTime.now());
        if (plan.getNextInspectionTime() == null) {
            plan.setNextInspectionTime(LocalDateTime.now().plusHours(plan.getFrequency()));
        }
        storage.inspectionPlans.put(plan.getId(), plan);
        return plan;
    }

    public void generatePlansForAllDevices() {
        List<Device> devices = deviceService.getAllDevices();
        for (Device device : devices) {
            if (storage.inspectionPlans.values().stream()
                    .noneMatch(p -> p.getDeviceId().equals(device.getId()))) {
                InspectionPlan plan = new InspectionPlan();
                plan.setDeviceId(device.getId());
                plan.setDeviceName(device.getName());
                plan.setDeviceType(device.getType());
                plan.setArea(device.getArea());
                plan.setRiskLevel(device.getRiskLevel());
                plan.setFrequency(device.getInspectionFrequency());
                plan.setRequiredSkills(getRequiredSkills(device.getType()));
                plan.setNextInspectionTime(LocalDateTime.now().plusHours(device.getInspectionFrequency()));
                createPlan(plan);
            }
        }
    }

    private List<String> getRequiredSkills(String deviceType) {
        if (deviceType == null) return Arrays.asList("基础巡检");
        switch (deviceType) {
            case "电气设备": return Arrays.asList("电气维修", "基础巡检");
            case "机械设备": return Arrays.asList("机械维修", "基础巡检");
            case "特种设备": return Arrays.asList("特种作业", "基础巡检");
            default: return Arrays.asList("基础巡检");
        }
    }

    public List<InspectionPlan> getAllPlans() {
        return new ArrayList<>(storage.inspectionPlans.values());
    }

    public InspectionPlan getPlanById(String id) {
        return storage.inspectionPlans.get(id);
    }

    public void updateNextInspectionTime(String planId) {
        InspectionPlan plan = storage.inspectionPlans.get(planId);
        if (plan != null) {
            plan.setNextInspectionTime(LocalDateTime.now().plusHours(plan.getFrequency()));
            plan.setUpdateTime(LocalDateTime.now());
        }
    }

    public List<InspectionPlan> getPlansDueForInspection() {
        LocalDateTime now = LocalDateTime.now();
        return storage.inspectionPlans.values().stream()
                .filter(p -> p.getNextInspectionTime() != null && !p.getNextInspectionTime().isAfter(now))
                .collect(Collectors.toList());
    }
}