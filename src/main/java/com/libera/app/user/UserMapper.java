package com.libera.app.user;

import java.util.Arrays;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.libera.app.customer.LogoStatus;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.services.B2Service;
import com.libera.app.user.roles.UserRole;
import com.libera.app.utils.Base64Converter;

@Service
public class UserMapper {

    public User toEntity(AdminUserRequest request, UserRole role, PasswordEncoder passwordEncoder,
            CustomerCompany customerCompany) {
        return User.builder()
                .fullname(request.getUserFullname())
                .email(request.getUserEmail())
                .phone(request.getUserPhone())
                .password(passwordEncoder.encode(request.getUserPassword()))
                .customerCompany(customerCompany)
                .roles(Arrays.asList(role))
                .build();
    }

    public User toUserRoot(AdminUserRequest request, UserRole role, PasswordEncoder passwordEncoder) {
        return User.builder()
                .fullname(request.getUserFullname())
                .email(request.getUserEmail())
                .phone(request.getUserPhone())
                .password(passwordEncoder.encode(request.getUserPassword()))
                .roles(Arrays.asList(role))
                .build();
    }

    public void updateUser(User user, AdminUserRequest request, PasswordEncoder passwordEncoder) {
        user.setFullname(request.getUserFullname());
        user.setEmail(request.getUserEmail());
        user.setPhone(request.getUserPhone());

        if (request.getUserPassword() != null && !request.getUserPassword().equals("")) {
            user.setPassword(passwordEncoder.encode(request.getUserPassword()));
        }
    }

    public UserListResponse toUserListResponse(User user, B2Service b2Service) {
        return UserListResponse.builder()
                .userId(Base64Converter.numberToBase64(user.getId()))
                .userFullname(user.getFullname())
                .userEmail(user.getEmail())
                .userPhone(user.getPhone())
                .companyId(user.getCustomerCompany() != null ? Base64Converter.numberToBase64(user.getCustomerCompany().getId()) : null)
                .companyName(user.getCustomerCompany() != null ? user.getCustomerCompany().getCompanyName() : null)
                .userRole(user.getRoles().get(0).getName())
                .logoStatus(user.getCustomerCompany() != null ? user.getCustomerCompany().getLogoStatus() : LogoStatus.DEFAULT)
                .logoExtension(user.getCustomerCompany() != null ? user.getCustomerCompany().getLogoExtension() : null)
                .build();
    }

}
