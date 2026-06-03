package com.raza.jobportal.controller;

import com.raza.jobportal.dto.JobDTO;
import com.raza.jobportal.entity.Application;
import com.raza.jobportal.entity.Job;
import com.raza.jobportal.service.JobService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {


    @Autowired
    private JobService service;

    @PostMapping("/create")
    //posting job by Recruiter
    public Job createJob(@Valid @RequestBody JobDTO dto){
        return service.createJob(dto);
    }



    @GetMapping
    public Page<Job> getAllJobs(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "5")
            int size,

            @RequestParam(defaultValue = "id")
            String sortBy
    ){

        return service.getAllJobs(
                page,
                size,
                sortBy
        );
    }

    @GetMapping("/{id}")
    public Job getJobById(@PathVariable Long id){
        return service.getJobById(id);
    }

    @PutMapping("/update/{id}")
    public Job updateJob(@PathVariable Long id, @RequestBody JobDTO dto){
        return service.updateJob(id, dto);
    }

    @DeleteMapping("/delete/{id}")
    public String deleteJob(@PathVariable Long id){
        return service.deleteJob(id);
    }

    @GetMapping("/my-jobs")
    public List<Job> getMyJobs(){
        return service.getMyJobs();
    }

    //recruiter can see their owm applications
    @GetMapping("/{jobId}/applications")
    public List<Application> getByJobId(@PathVariable Long jobId){
        return service.getByJobId(jobId);
    }

    //search by using job title
    @GetMapping("/search")
    public List<JobDTO> searchJobs(@RequestParam String title){
        return service.searchJobs(title);
    }



}
