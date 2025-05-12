package com.libera.app.user;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.exceptions.OperationNotPermittedException;
import com.libera.app.services.B2Service;
import com.libera.app.user.roles.UserRoleRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final UserRoleRepository userRoleRepository;
    private final UserMapper mapper;
    private final B2Service b2Service;

    public Long countAllUsers() {
        return repository.countUsersWithAdminOrUserRole();
    }

    @Transactional
    public void createUserRoot(AdminUserRequest request) {
        var role = userRoleRepository.findByName("ROOT")
                .orElseThrow(() -> new EntityNotFoundException("Role não encontrada"));
        User user = mapper.toUserRoot(request, role, passwordEncoder);
        repository.save(user);
    }

    @Transactional
    public void createUser(AdminUserRequest request, CustomerCompany company) {
        if(request.getRole() == null || request.getRole().isBlank()) {
            throw new OperationNotPermittedException("Informe o papel do usuário");
        }
        var role = userRoleRepository.findByName(request.getRole())
                .orElseThrow(() -> new EntityNotFoundException("Role não encontrada"));
        User user = mapper.toEntity(request, role, passwordEncoder, company);
        repository.save(user);
    }

    public List<UserListResponse> listAllUsersRoot() {
        return repository.findAllRootUsers()
                .stream()
                .map(user -> mapper.toUserListResponse(user, b2Service))
                .toList();
    }
    
    public List<UserListResponse> listAllUsersRootByName(String name) {
        return repository.listAllUsersRootByName(name)
                .stream()
                .map(user -> mapper.toUserListResponse(user, b2Service))
                .toList();
    }

    public List<UserListResponse> listAllUsers(CustomerCompany company) {
        return repository.findAllUsersByCompanyId(company.getId())
                .stream()
                .map(user -> mapper.toUserListResponse(user, b2Service))
                .toList();
    }

    public List<UserListResponse> listAllUsersByName(CustomerCompany customerCompany, String name) {
        return repository.findAllUsersByCompanyIdAndName(customerCompany.getId(), name)
                .stream()
                .map(user -> mapper.toUserListResponse(user, b2Service))
                .toList();
    }
}
