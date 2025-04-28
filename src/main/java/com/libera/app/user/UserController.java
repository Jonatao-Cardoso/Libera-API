package com.libera.app.user;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

    @PostMapping("/root/create")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria um novo usuário com papel ROOT")
    @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso")
    public void createUserRoot(@RequestBody @Valid AdminUserRequest request) {
        service.createUserRoot(request);
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria um novo usuário com papel USER")
    @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso")
    public void createUser(@RequestBody @Valid AdminUserRequest request, @AuthenticationPrincipal User user) {
        service.createUser(request, user.getCustomerCompany());
    }

    @GetMapping("/root/list")
    @Operation(summary = "Lista todos os usuários com papel ROOT")
    @ApiResponse(responseCode = "200", description = "Lista de usuários com papel ROOT")
    public ResponseEntity<List<UserListResponse>> listAllUsersRoot() {
        return ResponseEntity.ok(service.listAllUsersRoot());
    }

    @GetMapping("/root/list/name")
    @Operation(summary = "Lista todos os usuários com papel ROOT")
    @ApiResponse(responseCode = "200", description = "Lista de usuários com papel ROOT")
    public ResponseEntity<List<UserListResponse>> listAllUsersRootByName(@RequestParam("name") String name) {
        return ResponseEntity.ok(service.listAllUsersRootByName(name));
    }

    @GetMapping("/list")
    @Operation(summary = "Lista todos os usuários de uma empresa cliente")
    @ApiResponse(responseCode = "200", description = "Lista de usuários")
    public ResponseEntity<List<UserListResponse>> listAllUsers(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.listAllUsers(user.getCustomerCompany()));
    }

    @GetMapping("/list/name")
    @Operation(summary = "Lista todos os usuários de uma empresa cliente")
    @ApiResponse(responseCode = "200", description = "Lista de usuários")
    public ResponseEntity<List<UserListResponse>> listAllUsersByName(@AuthenticationPrincipal User user,
            @RequestParam("name") String name) {
        return ResponseEntity.ok(service.listAllUsersByName(user.getCustomerCompany(), name));
    }

}
