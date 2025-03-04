package com.libera.app.customer.company;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.backblaze.b2.client.exceptions.B2Exception;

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
    public ResponseEntity<String> createCustomerCompany(@RequestBody @Valid CustomerCompanyRequest request)
            throws B2Exception, IOException {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(service.createCustomerCompany(request));
    }

    @PutMapping("/update/information/{customerId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void updateCustomerCompany(@RequestBody @Valid CustomerCompanyRequest request,
            @PathVariable("customerId") String customerId) {
        service.updateCustomerCompany(request, customerId);
    }

    @PostMapping("/update/picture/{customerId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void updateCustomerCompanyPicture(@RequestParam("picture") MultipartFile file,
            @PathVariable("customerId") String customerId) {
        service.updateCustomerCompanyPicture(file, customerId);
    }

    @PatchMapping("/delete/picture/{customerId}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteCustomerCompanyPicture(@PathVariable("customerId") String customerId) {
        service.deleteCustomerCompanyPicture(customerId);
    }

    @GetMapping
    public ResponseEntity<List<CustomerCompanyResponse>> getCustomerCompany() {
        return ResponseEntity.ok(service.getCustomerCompany());
    }

    @GetMapping("/search")
    public ResponseEntity<List<CustomerCompanyResponse>> getCustomerCompanyByName(
            @RequestParam(value = "name", required = true, defaultValue = "%%") String name) {
        return ResponseEntity.ok(service.getCustomerCompanyByName(name));
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerCompanyResponse> getCustomerCompanyById(
            @PathVariable("customerId") String customerId) {
        return ResponseEntity.ok(service.getCustomerCompanyById(customerId));
    }

    @DeleteMapping("/{customerId}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteCustomerCompany(@PathVariable("customerId") String customerId) {
        service.deleteCustomerCompany(customerId);
    }

    @GetMapping("/count/all")
    public ResponseEntity<Long> countAllCustomerCompany() {
        return ResponseEntity.ok(service.countAllCustomerCompany());
    }

}
