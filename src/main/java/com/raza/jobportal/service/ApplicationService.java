package com.raza.jobportal.service;

import com.raza.jobportal.dto.ApplicationDTO;
import com.raza.jobportal.dto.UpdateApplicationStatusDTO;
import com.raza.jobportal.entity.Application;
import com.raza.jobportal.entity.Job;
import com.raza.jobportal.entity.User;
import com.raza.jobportal.enums.ApplicationStatus;
import com.raza.jobportal.exception.ResourceNotFoundException;
import com.raza.jobportal.repository.ApplicationRepository;
import com.raza.jobportal.repository.JobRepository;
import com.raza.jobportal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    public Application applyJob(ApplicationDTO dto) {
        //// GET LOGGED-IN USER EMAIL {Now: user identity comes from: JWT token NOT from request body.}
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        //get user
        User user = userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User Not Found"));
        Optional<Application> existingApplication = applicationRepository.findByUserIdAndJobId(user.getId(),dto.getJobId());
        if(existingApplication.isPresent()) throw new RuntimeException("You already applied for this job");
        //get job
        Job job = jobRepository.findById(dto.getJobId()).orElseThrow(()->new ResourceNotFoundException("Job Not Found!!"));
        Application app = new Application();
        app.setUser(user);
        app.setJob(job);
        app.setStatus(ApplicationStatus.APPLIED);
        return applicationRepository.save(app);
    }

    public List<Application> getByUserId(Long userId) {
        return applicationRepository.findByUserId(userId);
    }

    public List<Application> getByJobId(Long jobId) {
        return applicationRepository.findByJobId(jobId);
    }

    public List<Application> myApplications() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User Not Found!!"));

        return applicationRepository.findByUserId(user.getId());
    }

    public Application updateStatus(Long applicationId, UpdateApplicationStatusDTO dto) {
        Application application = applicationRepository.findById(applicationId).orElseThrow(()->new ResourceNotFoundException("Application not Found!!"));
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User recruiter = userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("recruiter Not Found!!"));
        if(!application.getJob().getRecruiter().getId().equals(recruiter.getId())){
            throw new RuntimeException("You cannot update this application");
        }
        application.setStatus(dto.getStatus());
        return applicationRepository.save(application);
    }

    public void updateStatus(Long id, ApplicationStatus status, String email){
        Application application = applicationRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Application not Found!!"));
        Job job = application.getJob();
        User recruiter = job.getRecruiter();
        if(!recruiter.getEmail().equals(email)){
            throw new RuntimeException("You are not authorized");
        }
        application.setStatus(status);
        applicationRepository.save(application);
    }
}
