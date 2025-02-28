package com.libera.app.department;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.exceptions.OperationNotPermittedException;
import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DepartmentService {

        private final DepartmentRepository departmentRepository;

        @Transactional
        public String createDepartment(DepartmentRequest request) {

                checking(departmentRepository, request);

                Department department = Department.builder()
                                .name(request.getName())
                                .acronym(request.getAcronym())
                                .build();

                return Base64Converter.numberToBase64(departmentRepository.save(department).getId());
        }

        private void checking(DepartmentRepository departmentRepository, DepartmentRequest request) {
                if (departmentRepository.existsByAcronym(request.getAcronym())) {
                        throw new OperationNotPermittedException("Já existe um departamento com a sigla informada");
                }
        }

        @Transactional
        public void updateDepartment(DepartmentRequest request, String departmentId) {

                checking(departmentRepository, request);

                Department department = departmentRepository.findById(Base64Converter.base64ToNumber(departmentId))
                                .orElseThrow(() -> new EntityNotFoundException("Departamento não encontrado"));

                department.setName(request.getName());
                department.setAcronym(request.getAcronym());

                departmentRepository.save(department);
        }

        @Transactional
        public void deleteDepartment(String departmentId) {
                Department department = departmentRepository.findById(Base64Converter.base64ToNumber(departmentId))
                                .orElseThrow(() -> new EntityNotFoundException("Departamento não encontrado"));

                departmentRepository.delete(department);
        }

        public DepartmentResponse getDepartment(String departmentId) {
                Department department = departmentRepository.findById(Base64Converter.base64ToNumber(departmentId))
                                .orElseThrow(() -> new EntityNotFoundException("Departamento não encontrado"));

                return DepartmentResponse.builder()
                                .id(Base64Converter.numberToBase64(department.getId()))
                                .name(department.getName())
                                .acronym(department.getAcronym())
                                .build();
        }

        public List<DepartmentResponse> getAllDepartments() {
                return departmentRepository.findAll().stream()
                                .map(department -> DepartmentResponse.builder()
                                                .id(Base64Converter.numberToBase64(department.getId()))
                                                .name(department.getName())
                                                .acronym(department.getAcronym())
                                                .build())
                                .toList();
        }

}
