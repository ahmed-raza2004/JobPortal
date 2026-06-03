package com.raza.jobportal.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "name is required")
    private String name;

    @Email(message = "invalid email")
    @Column(unique = true)
    private String email;

    @NotNull(message = "password is required")
    private String password;

    @NotNull(message = "role is required")
    private String role;

    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Application> applications;

    @JsonIgnore
    @OneToMany(mappedBy = "recruiter")//One recruiter has many jobs
    private List<Job> jobs;

    private String resumeUrl;


}
