package com.raza.jobportal.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.raza.jobportal.enums.ApplicationStatus;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //// MANY applications can belong to ONE user
    /// Foreign Keys :: user_id → user.id
    /// job_id  → job.id
    @JsonIgnore//it is used to avoid Application -> User relationship in output screen and print without user details { we can use DTO here}
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "job_id")//name of the column in application table......{hibernate directly take the primary key from job table and user in job_id column
    private Job job;  //@ManyToOne  -> automatically creates: foreign key reference to primary key of parent table.
    //@JoinColumn is only used to customize column name



    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;


}
