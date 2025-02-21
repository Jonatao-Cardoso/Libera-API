package com.libera.app.service;

import java.math.BigDecimal;

import com.libera.app.department.DepartmentResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ServiceResponse {
    private String serviceId;
    private String acronym;

    private String name;
    private BigDecimal price;
    private BigDecimal rate;

    private String description;
    private String whenToUse;
    private int term;
    private DepartmentResponse department;
}
