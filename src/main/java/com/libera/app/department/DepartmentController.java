package com.libera.app.department;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/departments")
@RequiredArgsConstructor
@Tag(name = "Departamento", description = "API para gerir departamentos")
public class DepartmentController {

    private final DepartmentService departmentService;

    @PostMapping
    public ResponseEntity<String> createDepartment(@RequestBody @Valid DepartmentRequest request) {
        return ResponseEntity.ok(departmentService.createDepartment(request));
    }

    @PutMapping("/update/{departmentId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void updateDepartment(@RequestBody @Valid DepartmentRequest request,
            @PathVariable("departmentId") String departmentId) {
        departmentService.updateDepartment(request, departmentId);
    }

    @DeleteMapping("/delete/{departmentId}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteDepartment(@PathVariable("departmentId") String departmentId) {
        departmentService.deleteDepartment(departmentId);
    }

    @GetMapping("/{departmentId}")
    public ResponseEntity<DepartmentResponse> getDepartment(@PathVariable("departmentId") String departmentId) {
        return ResponseEntity.ok(departmentService.getDepartment(departmentId));
    }

    @GetMapping
    public ResponseEntity<List<DepartmentResponse>> getAllDepartments () {
        return ResponseEntity.ok(departmentService.getAllDepartments());
    }

}
