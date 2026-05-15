package com.inspection.controller;

import com.inspection.entity.Part;
import com.inspection.service.PartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/parts")
@CrossOrigin(origins = "http://localhost:3003")
public class PartController {
    @Autowired
    private PartService partService;

    @PostMapping
    public Part createPart(@RequestBody Part part) {
        return partService.createPart(part);
    }

    @GetMapping
    public List<Part> getAllParts() {
        return partService.getAllParts();
    }

    @GetMapping("/{id}")
    public Part getPartById(@PathVariable String id) {
        return partService.getPartById(id);
    }

    @PutMapping
    public Part updatePart(@RequestBody Part part) {
        return partService.updatePart(part);
    }

    @DeleteMapping("/{id}")
    public void deletePart(@PathVariable String id) {
        partService.deletePart(id);
    }

    @GetMapping("/low-stock")
    public List<Part> getLowStockParts() {
        return partService.getLowStockParts();
    }

    @PutMapping("/{id}/stock")
    public void updateStock(@PathVariable String id, @RequestBody Map<String, Integer> params) {
        partService.updateStock(id, params.get("quantityChange"));
    }
}