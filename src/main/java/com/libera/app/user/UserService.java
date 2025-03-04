package com.libera.app.user;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;

    public Long countAllUsers() {
        return repository.countUsersWithAdminOrUserRole();
    }
}
