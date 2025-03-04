package com.libera.app.user;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/users")
@Tag(name = "Usuário", description = "API para os usuários")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    @GetMapping("/count")
    public Long countAllUsers() {
        return service.countAllUsers();
    }
    
}
