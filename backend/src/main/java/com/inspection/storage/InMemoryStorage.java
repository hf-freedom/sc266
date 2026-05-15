package com.inspection.storage;

import com.inspection.entity.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryStorage {
    public final Map<String, Device> devices = new ConcurrentHashMap<>();
    public final Map<String, Personnel> personnel = new ConcurrentHashMap<>();
    public final Map<String, InspectionPlan> inspectionPlans = new ConcurrentHashMap<>();
    public final Map<String, InspectionTask> inspectionTasks = new ConcurrentHashMap<>();
    public final Map<String, WorkOrder> workOrders = new ConcurrentHashMap<>();
    public final Map<String, Part> parts = new ConcurrentHashMap<>();
    public final List<String> notifications = new ArrayList<>();
}