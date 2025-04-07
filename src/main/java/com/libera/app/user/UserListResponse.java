package com.libera.app.user;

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
public class UserListResponse {
    private String companyId;
    private String companyName;
    private String userId;
    private String userFullname;
    private String userEmail;
    private String userPhone;
    private String userRole;

    private LogoStatus logoStatus;

    private String logoUrl;
    private String logoExtension;
}
