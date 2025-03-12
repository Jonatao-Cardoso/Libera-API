package com.libera.app.vendor;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

import com.libera.app.invoice.customer.CustomerRequest;
import com.libera.app.invoice.customer.CustomerResponse;
import com.libera.app.invoice.customer.CustomerService;
import com.libera.app.user.User;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/vendors")
@RequiredArgsConstructor
@Tag(name = "Vendor", description = "API para os fornecedores")
public class VendorController {

    private final CustomerService service;

    @PostMapping
    public ResponseEntity<String> saveCustomer(@RequestBody @Valid CustomerRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.saveCustomer(request, user));
    }

    @PutMapping("/{vendorId}")
    @ResponseStatus(HttpStatus.OK)
    public void updateCustomer(@PathVariable("vendorId") String vendorId,
            @RequestBody @Valid CustomerRequest request) {
        service.updateCustomer(vendorId, request);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> findAllCustomersByCompany(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.findAllCustomersByCompany(user));
    }

    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponse>> findAllCustomersBySearching(@RequestParam("search") String search,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.findAllCustomersBySearching(search, user));
    }

    @GetMapping("/one/{vendorId}")
    public ResponseEntity<CustomerResponse> findCustomerById(@PathVariable("vendorId") String vendorId) {
        return ResponseEntity.ok(service.findCustomerById(vendorId));
    }

    @DeleteMapping("/{vendorId}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteCustomer(@PathVariable("vendorId") String vendorId) {
        service.deleteCustomer(vendorId);
    }

}
