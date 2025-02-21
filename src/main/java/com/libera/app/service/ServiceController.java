package com.libera.app.service;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/services")
@RequiredArgsConstructor
@Tag(name = "Serviços", description = "API para gerir os serviços")
public class ServiceController {

    private final ServiceService serviceService;

    @PostMapping
    public ResponseEntity<String> createService(@RequestBody @Valid ServiceRequest request) {
        return ResponseEntity.ok(serviceService.createService(request));
    }

    @PutMapping("/update/{serviceId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void updateService(@RequestBody @Valid ServiceRequest request, @PathVariable("serviceId") String serviceId) {
        serviceService.updateService(request, serviceId);
    }

    @DeleteMapping("/{serviceId}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteService (@PathVariable("serviceId") String serviceId) {
        serviceService.deleteService(serviceId);
    }

    @GetMapping("/{serviceId}")
    public ResponseEntity<ServiceResponse> getServiceById (@PathVariable("serviceId") String serviceId) {
        return ResponseEntity.ok(serviceService.getServiceById(serviceId));
    }

    @GetMapping
    public ResponseEntity<List<ServiceResponse>> getAllServices () {
        return ResponseEntity.ok(serviceService.getAllServices());
    }

    @GetMapping("/search")
    public ResponseEntity<List<ServiceResponse>> getAllServicesByNameOrAcronym (@RequestParam("search") String search) {
        return ResponseEntity.ok(serviceService.getAllServicesByNameOrAcronym(search));
    }

    @GetMapping("/search/filter")
    public ResponseEntity<List<ServiceResponse>> getAllServicesByDepartment (@RequestParam("departmentId") String departmentId) {
        return ResponseEntity.ok(serviceService.getAllServicesByDepartment(departmentId));
    }

}
