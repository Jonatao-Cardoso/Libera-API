package com.libera.app.vendor;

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
@RequestMapping("/api/v1/libera/vendors")
@RequiredArgsConstructor
@Tag(name = "Vendor", description = "API para os fornecedores")
public class VendorController {

    private final VendorService service;

    @PostMapping
    public ResponseEntity<String> saveVendor(@RequestBody @Valid VendorRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.saveVendor(request, user));
    }

    @PutMapping("/{vendorId}")
    @ResponseStatus(HttpStatus.OK)
    public void updateVendor(@PathVariable("vendorId") String vendorId,
            @RequestBody @Valid VendorRequest request) {
        service.updateVendor(vendorId, request);
    }

    @PostMapping("/update/picture/{vendorId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void updateVendorPicture(@RequestParam("picture") MultipartFile file,
            @PathVariable("vendorId") String vendorId, @AuthenticationPrincipal User user)
            throws B2Exception, IOException {
        service.updateVendorPicture(file, vendorId, user);
    }

    @GetMapping
    public ResponseEntity<List<VendorResponse>> findAllVendorsByCompany(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.findAllVendorsByCompany(user));
    }

    @GetMapping("/search")
    public ResponseEntity<List<VendorResponse>> findAllVendorsBySearching(@RequestParam("search") String search,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.findAllVendorsBySearching(search, user));
    }

    @GetMapping("/one/{vendorId}")
    public ResponseEntity<VendorResponse> findVendorById(@PathVariable("vendorId") String vendorId) {
        return ResponseEntity.ok(service.findVendorById(vendorId));
    }

    @DeleteMapping("/{vendorId}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteVendor(@PathVariable("vendorId") String vendorId) {
        service.deleteVendor(vendorId);
    }

}
