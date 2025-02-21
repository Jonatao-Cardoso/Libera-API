package com.libera.app.service;

import org.springframework.stereotype.Service;

import com.libera.app.department.Department;
import com.libera.app.department.DepartmentResponse;
import com.libera.app.utils.Base64Converter;

@Service
public class ServiceMapper {

    public SService toService(ServiceRequest request, Department department) {
        return SService.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .acronym(request.getAcronym())
                .department(department)
                .rate(request.getRate())
                .term(request.getTerm())
                .whenToUse(request.getWhenToUse())
                .build();
    }

    public void updateService(ServiceRequest request, SService service, Department department) {
        service.setName(request.getName());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());
        service.setAcronym(request.getAcronym());
        service.setDepartment(department);
        service.setRate(request.getRate());
        service.setTerm(request.getTerm());
        service.setWhenToUse(request.getWhenToUse());

    }

    public ServiceResponse toServiceResponse(SService service) {
        return ServiceResponse.builder()
                .serviceId(Base64Converter.numberToBase64(service.getId()))
                .name(service.getName())
                .description(service.getDescription())
                .price(service.getPrice())
                .acronym(service.getAcronym())
                .department(DepartmentResponse.builder()
                        .name(service.getDepartment().getName())
                        .acronym(service.getDepartment().getAcronym())
                        .build())
                .rate(service.getRate())
                .term(service.getTerm())
                .whenToUse(service.getWhenToUse())
                .build();
    }

}
