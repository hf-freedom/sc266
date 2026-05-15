package com.inspection.service;

import com.inspection.entity.Personnel;
import com.inspection.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PersonnelService {
    @Autowired
    private InMemoryStorage storage;

    public Personnel createPersonnel(Personnel personnel) {
        personnel.setId(UUID.randomUUID().toString());
        personnel.setCreateTime(LocalDateTime.now());
        personnel.setUpdateTime(LocalDateTime.now());
        storage.personnel.put(personnel.getId(), personnel);
        return personnel;
    }

    public List<Personnel> getAllPersonnel() {
        return new ArrayList<>(storage.personnel.values());
    }

    public Personnel getPersonnelById(String id) {
        return storage.personnel.get(id);
    }

    public Personnel updatePersonnel(Personnel personnel) {
        personnel.setUpdateTime(LocalDateTime.now());
        storage.personnel.put(personnel.getId(), personnel);
        return personnel;
    }

    public void deletePersonnel(String id) {
        storage.personnel.remove(id);
    }

    public List<Personnel> getPersonnelBySkill(String skill) {
        return storage.personnel.values().stream()
                .filter(p -> p.getSkills() != null && p.getSkills().contains(skill))
                .collect(Collectors.toList());
    }

    public List<Personnel> getSupervisors() {
        return storage.personnel.values().stream()
                .filter(p -> Boolean.TRUE.equals(p.getIsSupervisor()))
                .collect(Collectors.toList());
    }
}