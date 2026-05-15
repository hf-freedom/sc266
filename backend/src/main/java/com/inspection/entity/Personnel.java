package com.inspection.entity;

import java.time.LocalDateTime;
import java.util.List;

public class Personnel {
    private String id;
    private String name;
    private String phone;
    private String email;
    private List<String> skills;
    private Boolean isSupervisor;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
    public Boolean getIsSupervisor() { return isSupervisor; }
    public void setIsSupervisor(Boolean isSupervisor) { this.isSupervisor = isSupervisor; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}