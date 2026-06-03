package com.raza.jobportal.repository;

import com.raza.jobportal.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application,Long> {

    Optional<Application> findByUserIdAndJobId(Long userId, Long jobId);
    // ALL APPLICATIONS OF ONE USER
    List<Application> findByUserId(Long userId);
    // ALL APPLICATIONS OF ONE JOB
    List<Application> findByJobId(Long jobId);
}
