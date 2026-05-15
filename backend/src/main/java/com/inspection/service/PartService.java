package com.inspection.service;

import com.inspection.entity.Part;
import com.inspection.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PartService {
    @Autowired
    private InMemoryStorage storage;

    public Part createPart(Part part) {
        part.setId(UUID.randomUUID().toString());
        part.setCreateTime(LocalDateTime.now());
        part.setUpdateTime(LocalDateTime.now());
        storage.parts.put(part.getId(), part);
        return part;
    }

    public List<Part> getAllParts() {
        return new ArrayList<>(storage.parts.values());
    }

    public Part getPartById(String id) {
        return storage.parts.get(id);
    }

    public Part updatePart(Part part) {
        part.setUpdateTime(LocalDateTime.now());
        storage.parts.put(part.getId(), part);
        return part;
    }

    public void deletePart(String id) {
        storage.parts.remove(id);
    }

    public void updateStock(String partId, Integer quantityChange) {
        Part part = storage.parts.get(partId);
        if (part != null) {
            int newQuantity = part.getQuantity() + quantityChange;
            part.setQuantity(Math.max(0, newQuantity));
            part.setUpdateTime(LocalDateTime.now());
            
            if (part.getQuantity() < part.getSafeStock()) {
                storage.notifications.add("备件[" + part.getName() + "]库存不足，请及时补货");
            }
        }
    }

    public List<Part> getLowStockParts() {
        List<Part> lowStock = new ArrayList<>();
        for (Part part : storage.parts.values()) {
            if (part.getQuantity() < part.getSafeStock()) {
                lowStock.add(part);
            }
        }
        return lowStock;
    }
}