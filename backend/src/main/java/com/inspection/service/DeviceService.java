package com.inspection.service;

import com.inspection.entity.Device;
import com.inspection.enums.DeviceStatus;
import com.inspection.enums.RiskLevel;
import com.inspection.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DeviceService {
    @Autowired
    private InMemoryStorage storage;

    public Device createDevice(Device device) {
        device.setId(UUID.randomUUID().toString());
        device.setStatus(DeviceStatus.NORMAL);
        device.setConsecutiveAbnormalCount(0);
        device.setInspectionFrequency(getDefaultFrequency(device.getRiskLevel()));
        device.setCreateTime(LocalDateTime.now());
        device.setUpdateTime(LocalDateTime.now());
        storage.devices.put(device.getId(), device);
        return device;
    }

    private Integer getDefaultFrequency(RiskLevel riskLevel) {
        if (riskLevel == null) return 24;
        switch (riskLevel) {
            case HIGH: return 8;
            case MEDIUM: return 24;
            case LOW: return 72;
            default: return 24;
        }
    }

    public List<Device> getAllDevices() {
        return new ArrayList<>(storage.devices.values());
    }

    public Device getDeviceById(String id) {
        return storage.devices.get(id);
    }

    public Device updateDevice(Device device) {
        device.setUpdateTime(LocalDateTime.now());
        storage.devices.put(device.getId(), device);
        return device;
    }

    public void deleteDevice(String id) {
        storage.devices.remove(id);
    }

    public void updateDeviceStatus(String deviceId, DeviceStatus status) {
        Device device = storage.devices.get(deviceId);
        if (device != null) {
            device.setStatus(status);
            device.setUpdateTime(LocalDateTime.now());
        }
    }

    public void incrementAbnormalCount(String deviceId) {
        Device device = storage.devices.get(deviceId);
        if (device != null) {
            device.setConsecutiveAbnormalCount(device.getConsecutiveAbnormalCount() + 1);
            if (device.getConsecutiveAbnormalCount() >= 3) {
                device.setInspectionFrequency(Math.max(2, device.getInspectionFrequency() / 2));
            }
            device.setUpdateTime(LocalDateTime.now());
        }
    }

    public void resetAbnormalCount(String deviceId) {
        Device device = storage.devices.get(deviceId);
        if (device != null) {
            device.setConsecutiveAbnormalCount(0);
            device.setInspectionFrequency(getDefaultFrequency(device.getRiskLevel()));
            device.setUpdateTime(LocalDateTime.now());
        }
    }

    public List<Device> getDevicesByArea(String area) {
        return storage.devices.values().stream()
                .filter(d -> area.equals(d.getArea()))
                .collect(Collectors.toList());
    }

    public List<Device> getDevicesByRiskLevel(RiskLevel riskLevel) {
        return storage.devices.values().stream()
                .filter(d -> riskLevel == d.getRiskLevel())
                .collect(Collectors.toList());
    }
}