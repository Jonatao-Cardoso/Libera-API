package com.libera.app.user;

import java.util.Arrays;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.user.roles.UserRole;

@Service
public class UserMapper {

    public User toEntity (UserRequest request, UserRole role, PasswordEncoder passwordEncoder, CustomerCompany customerCompany) {
        return User.builder()
            .fullname(request.getUserFullname())
            .email(request.getUserEmail())
            .phone(request.getUserPhone())
            .password(passwordEncoder.encode(request.getUserPassword()))
            .customerCompany(customerCompany)
            .roles(Arrays.asList(role))
            .build();
    }

    public void updateUser (User user, UserRequest request, PasswordEncoder passwordEncoder) {
        user.setFullname(request.getUserFullname());
        user.setEmail(request.getUserEmail());
        user.setPhone(request.getUserPhone());
        
        if(request.getUserPassword() != null && !request.getUserPassword().equals("")) {
            user.setPassword(passwordEncoder.encode(request.getUserPassword()));
        }
    }

}
