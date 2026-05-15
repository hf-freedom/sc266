package com.inspection.config;

import com.inspection.entity.Device;
import com.inspection.entity.Part;
import com.inspection.entity.Personnel;
import com.inspection.enums.RiskLevel;
import com.inspection.service.DeviceService;
import com.inspection.service.PartService;
import com.inspection.service.PersonnelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private PersonnelService personnelService;
    @Autowired
    private PartService partService;

    @Override
    public void run(String... args) {
        Personnel p1 = new Personnel();
        p1.setName("张三");
        p1.setPhone("13800138001");
        p1.setSkills(Arrays.asList("基础巡检", "电气维修"));
        p1.setIsSupervisor(false);
        personnelService.createPersonnel(p1);

        Personnel p2 = new Personnel();
        p2.setName("李四");
        p2.setPhone("13800138002");
        p2.setSkills(Arrays.asList("基础巡检", "机械维修"));
        p2.setIsSupervisor(false);
        personnelService.createPersonnel(p2);

        Personnel p3 = new Personnel();
        p3.setName("王主管");
        p3.setPhone("13800138003");
        p3.setSkills(Arrays.asList("特种作业", "维修"));
        p3.setIsSupervisor(true);
        personnelService.createPersonnel(p3);

        Device d1 = new Device();
        d1.setName("高压配电柜-01");
        d1.setType("电气设备");
        d1.setArea("A区");
        d1.setRiskLevel(RiskLevel.HIGH);
        d1.setDescription("主配电设备");
        deviceService.createDevice(d1);

        Device d2 = new Device();
        d2.setName("电机组-01");
        d2.setType("机械设备");
        d2.setArea("B区");
        d2.setRiskLevel(RiskLevel.MEDIUM);
        d2.setDescription("主生产电机");
        deviceService.createDevice(d2);

        Device d3 = new Device();
        d3.setName("照明系统");
        d3.setType("通用设备");
        d3.setArea("C区");
        d3.setRiskLevel(RiskLevel.LOW);
        d3.setDescription("厂区照明");
        deviceService.createDevice(d3);

        Part part1 = new Part();
        part1.setName("断路器");
        part1.setModel("CW1-2000");
        part1.setQuantity(10);
        part1.setSafeStock(5);
        partService.createPart(part1);

        Part part2 = new Part();
        part2.setName("接触器");
        part2.setModel("CJ20-100");
        part2.setQuantity(3);
        part2.setSafeStock(5);
        partService.createPart(part2);

        Part part3 = new Part();
        part3.setName("轴承");
        part3.setModel("6205");
        part3.setQuantity(20);
        part3.setSafeStock(10);
        partService.createPart(part3);
    }
}