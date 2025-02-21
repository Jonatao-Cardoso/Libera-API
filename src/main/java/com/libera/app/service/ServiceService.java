package com.libera.app.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.department.Department;
import com.libera.app.department.DepartmentRepository;
import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ServiceService {

    private final ServiceRepository serviceRepository;
    private final ServiceMapper serviceMapper;
    private final DepartmentRepository departmentRepository;

    @Transactional
    public String createService(ServiceRequest request) {
        Department department = departmentRepository.findById(Base64Converter.base64ToNumber(request.getDepartmentId()))
                .orElseThrow(() -> new EntityNotFoundException("Departamento não encontrado"));

        SService service = serviceMapper.toService(request, department);
        return Base64Converter.numberToBase64(serviceRepository.save(service).getId());
    }

    @Transactional
    public void updateService(ServiceRequest request, String serviceId) {
        SService service = serviceRepository.findById(Base64Converter.base64ToNumber(serviceId))
                .orElseThrow(() -> new EntityNotFoundException("Serviço não encontrado"));

        Department department = departmentRepository.findById(Base64Converter.base64ToNumber(request.getDepartmentId()))
                .orElseThrow(() -> new EntityNotFoundException("Departamento não encontrado"));

        serviceMapper.updateService(request, service, department);
        serviceRepository.save(service);
    }

    public List<ServiceResponse> getAllServices() {
        return serviceRepository.findAll().stream().map(serviceMapper::toServiceResponse).toList();
    }

    public List<ServiceResponse> getAllServicesByNameOrAcronym(String search) {
        return serviceRepository.findByNameContainingIgnoreCaseOrAcronymContainingIgnoreCase(search, search).stream()
                .map(serviceMapper::toServiceResponse).toList();
    }

    public List<ServiceResponse> getAllServicesByDepartment(String departmentId) {
        return serviceRepository.findByDepartmentId(Base64Converter.base64ToNumber(departmentId)).stream()
                .map(serviceMapper::toServiceResponse).toList();
    }

    @Transactional
    public void deleteService(String serviceId) {
        SService service = serviceRepository.findById(Base64Converter.base64ToNumber(serviceId))
                .orElseThrow(() -> new EntityNotFoundException("Serviço não encontrado"));

        serviceRepository.delete(service);
    }

    public ServiceResponse getServiceById(String serviceId) {
        SService service = serviceRepository.findById(Base64Converter.base64ToNumber(serviceId))
                .orElseThrow(() -> new EntityNotFoundException("Serviço não encontrado"));

        return serviceMapper.toServiceResponse(service);
    }

}
