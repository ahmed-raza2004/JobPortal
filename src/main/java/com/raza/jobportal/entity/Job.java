package com.raza.jobportal.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String company;

    private String location;

    private Double salary;

    @Column(length = 2000)
    private String description;

    @JsonIgnore//it is used avoid recursion like : Application -> Job -> Application -> job...... infinity...
    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL)//"job"-> field name in Application class you given for Job job....
    private List<Application> applications;

    @JsonIgnore//it used to avoid the showing of recruiter details..
    @ManyToOne
    @JoinColumn(name = "recruiter_id")
    private  User recruiter;

}
