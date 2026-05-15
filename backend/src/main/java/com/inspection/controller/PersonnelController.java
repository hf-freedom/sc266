package com.inspection.controller;

import com.inspection.entity.Personnel;
import com.inspection.service.PersonnelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personnel")
@CrossOrigin(origins = "http://localhost:3003")
public class PersonnelController {
    @Autowired
    private PersonnelService personnelService;

    @PostMapping
    public Personnel createPersonnel(@RequestBody Personnel personnel) {
        return personnelService.createPersonnel(personnel);
    }

    @GetMapping
    public List<Personnel> getAllPersonnel() {
        return personnelService.getAllPersonnel();
    }

    @GetMapping("/{id}")
    public Personnel getPersonnelById(@PathVariable String id) {
        return personnelService.getPersonnelById(id);
    }

    @PutMapping
    public Personnel updatePersonnel(@RequestBody Personnel personnel) {
        return personnelService.updatePersonnel(personnel);
    }

    @DeleteMapping("/{id}")
    public void deletePersonnel(@PathVariable String id) {
        personnelService.deletePersonnel(id);
    }
}