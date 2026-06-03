package com.raza.jobportal.service;

import com.raza.jobportal.entity.Application;
import com.raza.jobportal.entity.Job;
import com.raza.jobportal.entity.User;
import com.raza.jobportal.exception.ResourceNotFoundException;
import com.raza.jobportal.repository.ApplicationRepository;
import com.raza.jobportal.repository.JobRepository;
import com.raza.jobportal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public String deleteUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("User Not Found!!!"));
        userRepository.delete(user);
        return "Deleted Successfully";
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }
}
