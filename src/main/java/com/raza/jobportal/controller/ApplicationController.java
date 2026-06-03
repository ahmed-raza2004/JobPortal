package com.raza.jobportal.controller;


import com.raza.jobportal.dto.ApplicationDTO;
import com.raza.jobportal.dto.UpdateApplicationStatusDTO;
import com.raza.jobportal.entity.Application;
import com.raza.jobportal.enums.ApplicationStatus;
import com.raza.jobportal.service.ApplicationService;
import jakarta.persistence.GeneratedValue;
import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {
    @Autowired
    private ApplicationService service;

    @PostMapping("/apply")
    //posting job
    public Application applyJob(@RequestBody ApplicationDTO dto){
        return service.applyJob(dto);
    }

    @GetMapping("/user/{userId}")
    //getting Applications by their userId
    public List<Application> getByUserId(@PathVariable Long userId){
        return service.getByUserId(userId);
    }

    @GetMapping("/job/{jobId}")
    //getting applications by jobId
    public List<Application> getByJobId(@PathVariable Long jobId){
        return service.getByJobId(jobId);
    }

    @GetMapping("/my-applications")
    //seeing applications belong to us
    public List<Application> myApplications(){
        return service.myApplications();
    }

    @PostMapping("/{id}/status")
    public Application updateStatus(@PathVariable Long id, @RequestBody UpdateApplicationStatusDTO dto){
        return service.updateStatus(id,dto);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<String> updateStatus(@PathVariable Long id, @RequestParam ApplicationStatus status, Authentication authentication){
        service.updateStatus(id, status, authentication.getName());
        return ResponseEntity.ok("Application status updates");
    }
}
