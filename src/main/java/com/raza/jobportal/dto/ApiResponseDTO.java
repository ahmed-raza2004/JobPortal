package com.raza.jobportal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiResponseDTO<T>{

    private Boolean success;

    private String message;

    private T data;
}
