package com.raza.jobportal.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplicationDTO {
    @NotNull(message = "job id is required")
    private Long jobId;
}
