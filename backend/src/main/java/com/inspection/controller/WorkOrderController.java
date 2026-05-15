package com.inspection.controller;

import com.inspection.entity.WorkOrder;
import com.inspection.service.WorkOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workorders")
@CrossOrigin(origins = "http://localhost:3003")
public class WorkOrderController {
    @Autowired
    private WorkOrderService workOrderService;

    @PostMapping
    public WorkOrder createWorkOrder(@RequestBody WorkOrder workOrder) {
        return workOrderService.createWorkOrder(workOrder);
    }

    @GetMapping
    public List<WorkOrder> getAllWorkOrders() {
        return workOrderService.getAllWorkOrders();
    }

    @GetMapping("/{id}")
    public WorkOrder getWorkOrderById(@PathVariable String id) {
        return workOrderService.getWorkOrderById(id);
    }

    @PutMapping
    public WorkOrder updateWorkOrder(@RequestBody WorkOrder workOrder) {
        return workOrderService.updateWorkOrder(workOrder);
    }

    @PostMapping("/{id}/approve")
    public void approveWorkOrder(@PathVariable String id, @RequestBody Map<String, Object> params) {
        String opinion = (String) params.get("approvalOpinion");
        Boolean approved = (Boolean) params.get("approved");
        workOrderService.approveWorkOrder(id, opinion, approved);
    }

    @PostMapping("/{id}/complete")
    public void completeWorkOrder(@PathVariable String id, @RequestBody Map<String, Object> params) {
        String solution = (String) params.get("solution");
        workOrderService.completeWorkOrder(id, solution);
    }

    @GetMapping("/pending-approval")
    public List<WorkOrder> getPendingApprovalWorkOrders() {
        return workOrderService.getPendingApprovalWorkOrders();
    }
}