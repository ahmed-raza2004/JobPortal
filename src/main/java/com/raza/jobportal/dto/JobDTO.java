package com.raza.jobportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class JobDTO {

    @NotBlank(message = "title is required")
    private String title;

    @NotBlank(message = "company is required")
    private String company;

    @NotBlank(message = "location is required")
    private String location;

    @NotNull(message = "salary is required")
    private Double salary;

    @NotBlank(message = "description is required")
    private String description;
}
