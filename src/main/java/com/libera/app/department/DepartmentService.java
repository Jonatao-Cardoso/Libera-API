package com.libera.app.department;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Transactional
    public String createDepartment(DepartmentRequest request) {
        Department department = Department.builder()
                .name(request.getName())
                .sigla(request.getSigla())
                .build();

        return Base64Converter.numberToBase64(departmentRepository.save(department).getId());
    }

    @Transactional
    public void updateDepartment(DepartmentRequest request, String departmentId) {
        Department department = departmentRepository.findById(Base64Converter.base64ToNumber(departmentId))
                .orElseThrow(() -> new EntityNotFoundException("Departamento não encontrado"));

        department.setName(request.getName());
        department.setSigla(request.getSigla());

        departmentRepository.save(department);
    }

    @Transactional
    public void deleteDepartment(String departmentId) {
        departmentRepository.deleteById(Base64Converter.base64ToNumber(departmentId));
    }

    public DepartmentResponse getDepartment(String departmentId) {
        Department department = departmentRepository.findById(Base64Converter.base64ToNumber(departmentId))
                .orElseThrow(() -> new EntityNotFoundException("Departamento não encontrado"));

        return DepartmentResponse.builder()
                .name(department.getName())
                .sigla(department.getSigla())
                .build();
    }

    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(department -> DepartmentResponse.builder()
                        .name(department.getName())
                        .sigla(department.getSigla())
                        .build())
                .toList();
    }

    
}
