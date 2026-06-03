package com.raza.jobportal.controller;

import com.raza.jobportal.entity.Application;
import com.raza.jobportal.entity.Job;
import com.raza.jobportal.entity.User;
import com.raza.jobportal.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/users")
    public List<User> getAllUsers(){
        return adminService.getAllUsers();
    }

    @DeleteMapping("/users/{id}")
    public String deleteUserById(@PathVariable Long id){
        return adminService.deleteUserById(id);
    }

    @GetMapping("/jobs")
    public List<Job> getAllJobs(){
       return adminService.getAllJobs();
    }

    @GetMapping("/applications")
    public List<Application> getAllApplications(){
        return adminService.getAllApplications();
    }
}
