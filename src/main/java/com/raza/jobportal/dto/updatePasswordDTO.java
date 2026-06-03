package com.raza.jobportal.dto;

import lombok.Data;

@Data
public class updatePasswordDTO {
    private String oldPassword;
    private String newPassword;
}
