package com.libera.app.customer.company;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/v1/libera/customer/company")
@RequiredArgsConstructor
@Tag(name = "Empresa Cliente", description = "API para as empresas clientes")
public class CustomerCompanyController {

    private final CustomerCompanyService service;

    @PostMapping
    public ResponseEntity<String> createCustomerCompany(@RequestBody @Valid CustomerCompanyRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(service.createCustomerCompany(request));
    }

    @PutMapping("/update/{customerId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void updateCustomerCompany(@RequestBody @Valid CustomerCompanyRequest request,
            @PathVariable("customerId") String customerId) {
        service.updateCustomerCompany(request, customerId);
    }

    @GetMapping
    public ResponseEntity<List<CustomerCompanyResponse>> getCustomerCompany() {
        return ResponseEntity.ok(service.getCustomerCompany());
    }

    @GetMapping("/search")
    public ResponseEntity<List<CustomerCompanyResponse>> getCustomerCompanyByName(@RequestParam("name") String name) {
        return ResponseEntity.ok(service.getCustomerCompanyByName(name));
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerCompanyResponse> getCustomerCompanyById(
            @PathVariable("customerId") String customerId) {
        return ResponseEntity.ok(service.getCustomerCompanyById(customerId));
    }

}
