package com.raza.jobportal.dto;

import com.raza.jobportal.enums.ApplicationStatus;
import lombok.Data;

@Data
public class UpdateApplicationStatusDTO {

    private ApplicationStatus status;
}
