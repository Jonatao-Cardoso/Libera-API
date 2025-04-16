package com.libera.app.customer.customer;

import java.io.IOException;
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
import org.springframework.web.multipart.MultipartFile;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.user.User;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/invoice/customers")
@RequiredArgsConstructor
@Tag(name = "Customer", description = "API para os clientes")
public class CustomerController {

    private final CustomerService service;

    @PostMapping
    public ResponseEntity<String> saveCustomer(@RequestBody @Valid CustomerRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.saveCustomer(request, user));
    }

    @PutMapping("/{customerId}")
    @ResponseStatus(HttpStatus.OK)
    public void updateCustomer(@PathVariable("customerId") String customerId,
            @RequestBody @Valid CustomerRequest request) {
        service.updateCustomer(customerId, request);
    }

    @PostMapping("/update/picture/{customerId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void updateCustomerPicture(@RequestParam("picture") MultipartFile file,
            @PathVariable("customerId") String customerId, @AuthenticationPrincipal User user)
            throws B2Exception, IOException {
        service.updateCustomerPicture(file, customerId, user);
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

    @GetMapping("/one/{customerId}")
    public ResponseEntity<CustomerResponse> findCustomerById(@PathVariable("customerId") String customerId) {
        return ResponseEntity.ok(service.findCustomerById(customerId));
    }

    @DeleteMapping("/{customerId}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteCustomer(@PathVariable("customerId") String customerId) {
        service.deleteCustomer(customerId);
    }

}
