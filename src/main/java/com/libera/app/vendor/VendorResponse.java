package com.libera.app.vendor;

import com.libera.app.customer.LogoStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VendorResponse {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String nif;
    private LogoStatus logoStatus;
    private String logoUrl;
    private String logoExtension;
    private String createdAt;
}
