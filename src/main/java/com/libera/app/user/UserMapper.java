package com.libera.app.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.libera.app.customer.company.CustomerCompany;

@Service
public class UserMapper {

    public User toEntity (UserRequest request, PasswordEncoder passwordEncoder, CustomerCompany customerCompany) {
        return User.builder()
            .fullname(request.getUserFullname())
            .email(request.getUserEmail())
            .phone(request.getUserPhone())
            .password(passwordEncoder.encode(request.getUserPassword()))
            .customerCompany(customerCompany)
            .build();
    }

}
