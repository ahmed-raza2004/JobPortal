package com.raza.jobportal.service;

import com.raza.jobportal.dto.JobDTO;
import com.raza.jobportal.entity.Application;
import com.raza.jobportal.entity.Job;
import com.raza.jobportal.entity.User;
import com.raza.jobportal.exception.ResourceNotFoundException;
import com.raza.jobportal.repository.ApplicationRepository;
import com.raza.jobportal.repository.JobRepository;
import com.raza.jobportal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    public Page<Job> getAllJobs(
            int page,
            int size,
            String sortBy
    ) {

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by(sortBy)
                );

        return jobRepository.findAll(pageable);
    }

    public Job createJob(JobDTO dto){
        //// GET LOGGED-IN USER EMAIL
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User Not Found!"));


        Job job = new Job();
        job.setTitle(dto.getTitle());
        job.setCompany(dto.getCompany());
        job.setLocation(dto.getLocation());
        job.setSalary(dto.getSalary());
        job.setDescription(dto.getDescription());
        job.setRecruiter(user);
        return jobRepository.save(job);
    }

//    public List<Job> getJobs() {
//        return jobRepository.findAll();
//    }

    public Job getJobById(Long id) {
        return jobRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Job Not Found!!"));
    }

    public Job updateJob(Long id, JobDTO dto) {
        Job job = validateJobOwnership(id);

        job.setTitle(dto.getTitle());
        job.setCompany(dto.getCompany());
        job.setSalary(dto.getSalary());
        job.setLocation(dto.getLocation());
        job.setDescription(dto.getDescription());

        return jobRepository.save(job);
    }

    public String deleteJob(Long id) {
        Job job = validateJobOwnership(id);
        jobRepository.delete(job);
        return "Deleted Successfully";
    }

    public List<Job> getMyJobs() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User recruiter = userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User Not Found!!"));
        return jobRepository.findByRecruiterId(recruiter.getId());
    }

    public Job validateJobOwnership(Long jobId){
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User recruiter = userRepository.findByEmail(email).orElseThrow(()-> new ResourceNotFoundException("User Not Found!!"));
        Job job = jobRepository.findById(jobId).orElseThrow(()->new ResourceNotFoundException("Job not Found!!"));
        if(!job.getRecruiter().getId().equals(recruiter.getId())) {
            throw new RuntimeException(
                    "You are not allowed to access this job");
        }
        return job;
    }

    public List<Application> getByJobId(Long jobId) {
        Job job = validateJobOwnership(jobId);
        return applicationRepository.findByJobId(job.getId());

    }

    public List<JobDTO> searchJobs(String title) {
        List<Job> jobs = jobRepository.findByTitleContainingIgnoreCase(title);
        return jobs.stream().map(this ::jobToDTO).toList();
    }

    public JobDTO jobToDTO(Job job){
        JobDTO dto = new JobDTO();
        dto.setTitle(job.getTitle());
        dto.setLocation(job.getLocation());
        dto.setCompany(job.getCompany());
        dto.setSalary(job.getSalary());
        dto.setDescription(job.getDescription());
        return dto;
    }
}
