package com.libera.app.customer.company;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.libera.app.bank.AccountNature;
import com.libera.app.bank.AccountType;
import com.libera.app.bank.Bank;
import com.libera.app.bank.BankRepository;
import com.libera.app.bank.BankType;
import com.libera.app.customer.LogoStatus;
import com.libera.app.document.DocumentRepository;
import com.libera.app.document.type.DocumentType;
import com.libera.app.document.type.DocumentTypeRepository;
import com.libera.app.email.EmailService;
import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.exceptions.OperationNotPermittedException;
import com.libera.app.notification.admin.NotificationAdminRepository;
import com.libera.app.notification.customer.NotificationCustomerRepository;
import com.libera.app.service.requests.ServiceRequestRepository;
import com.libera.app.user.User;
import com.libera.app.user.UserMapper;
import com.libera.app.user.UserRepository;
import com.libera.app.user.UserResponse;
import com.libera.app.user.roles.UserRole;
import com.libera.app.user.roles.UserRoleRepository;
import com.libera.app.user.tokens.UserJwtTokenRepository;
import com.libera.app.utils.Base64Converter;
import com.libera.app.utils.FileUtils;
import com.resend.core.exception.ResendException;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerCompanyService {

    private final CustomerCompanyRepository repository;
    private final UserRepository userRepository;
    private final CustomerCompanyMapper mapper;
    private final UserMapper userMapper;
    private final DocumentTypeRepository documentTypeRepository;
    private final DocumentRepository documentRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRoleRepository roleRepository;
    private final NotificationAdminRepository notificationAdminRepository;
    private final NotificationCustomerRepository notificationCustomerRepository;
    private final UserJwtTokenRepository userJwtTokenRepository;
    private final BankRepository bankRepository;
    private final EmailService emailService;
    private final ServiceRequestRepository serviceRequestRepository;

    @Value("${application.frontend.url}")
    private String frontendUrl;
    @Value("${application.data-storage}")
    private String storagePath;

    @Transactional
    public String createCustomerCompany(CustomerCompanyRequest request) throws IOException, ResendException {
        validations(request);

        CustomerCompany customerCompany = mapper.toEntity(request);
        repository.save(customerCompany);

        UserRole role = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new EntityNotFoundException("Role não encontrada"));

        User user = userMapper.toEntity(request.getUser(), role, passwordEncoder, customerCompany);
        userRepository.save(user);

        Set<DocumentType> documentTypes = documentTypeRepository.findAllById(request.getAllowedDocumentIds().stream()
                .map(Base64Converter::base64ToNumber).toList()).stream().collect(HashSet::new, Set::add, Set::addAll);

        customerCompany.getAllowedDocumentTypes().addAll(documentTypes);

        repository.save(customerCompany);

        Files.createDirectories(Paths.get(storagePath + "/empresas/emp"
                + (customerCompany.getId() < 10 ? "0" + customerCompany.getId() : customerCompany.getId())));

        Bank cash = Bank.builder()
                .bankAcronym("CASH")
                .accountNature(AccountNature.MAIN_ACCOUNT)
                .accountType(AccountType.CHECKING_ACCOUNT)
                .type(BankType.CASH)
                .customerCompany(customerCompany)
                .build();

        bankRepository.save(cash);

        emailService.sendEmail(Arrays.asList(user.getEmail()), "Bem-vindo ao Libera",
                "welcome",
                Map.of("fullname", user.getFullname(), "companyName", customerCompany.getCompanyName(), "username",
                        user.getEmail(), "password", request.getUser().getUserPassword(), "loginUrl",
                        frontendUrl + "/login"));

        return Base64Converter.numberToBase64(customerCompany.getId());
    }

    private void validations(CustomerCompanyRequest request) {
        if (repository.existsByCompanyNif(request.getCompanyNif())) {
            throw new OperationNotPermittedException("Já existe uma empresa cliente com este NIF");
        }

        if (userRepository.existsByEmail(request.getUser().getUserEmail())) {
            throw new OperationNotPermittedException("Já existe um usuário com este endereço de email");
        }

        if (userRepository.existsByPhone(request.getUser().getUserPhone())) {
            throw new OperationNotPermittedException("Já existe um usuário com este telemóvel");
        }
    }

    @Transactional
    public void updateCustomerCompany(CustomerCompanyRequest request, String customerId) {
        CustomerCompany customerCompany = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Empresa cliente não encontrada"));

        User admin = userRepository.findAdminUserByCompanyId(customerCompany.getId())
                .orElseThrow(() -> new EntityNotFoundException("Usuário administrador não encontrado"));

        if (!request.getCompanyNif().equals(customerCompany.getCompanyNif())) {
            validations(request);
        }

        if (!request.getUser().getUserEmail().equals(admin.getEmail())) {
            validations(request);
        }

        if (!request.getUser().getUserPhone().equals(admin.getPhone())) {
            validations(request);
        }

        userMapper.updateUser(admin, request.getUser(), passwordEncoder);
        mapper.updateEntity(customerCompany, request);

        Set<DocumentType> documentTypes = documentTypeRepository.findAllById(request.getAllowedDocumentIds().stream()
                .map(Base64Converter::base64ToNumber).toList()).stream().collect(HashSet::new, Set::add, Set::addAll);

        customerCompany.getAllowedDocumentTypes().removeIf(type -> !documentTypes.contains(type));
        customerCompany.getAllowedDocumentTypes().addAll(documentTypes);

        repository.save(customerCompany);
        userRepository.save(admin);
    }

    public List<CustomerCompanyResponse> getCustomerCompany() {
        return repository.findAll().stream().map(customer -> mapper.toResponse(customer)).toList();
    }

    public List<CustomerCompanyResponse> getCustomerCompanyByName(String name) {
        return repository.findByCompanyName("%" + name + "%").stream()
                .map(customer -> mapper.toResponse(customer)).toList();
    }

    public CustomerCompanyResponse getCustomerCompanyById(String customerId) {
        CustomerCompany company = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Empresa cliente não encontrada"));

        User user = getAdminUserFromCompany(company).get();

        CustomerCompanyResponse response = mapper.toResponse(company);

        response.setUser(UserResponse.builder().userEmail(user.getEmail()).userFullname(user.getFullname())
                .userId(Base64Converter.numberToBase64(user.getId())).userPhone(user.getPhone()).build());
        return response;
    }

    public CustomerCompany getCustomerCompanyByIdEntity(String customerId) {
        return repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Empresa cliente não encontrada"));
    }

    public Optional<User> getAdminUserFromCompany(CustomerCompany company) {
        return company.getUsers().stream()
                .filter(user -> user.getRoles().stream()
                        .anyMatch(role -> "ADMIN".equals(role.getName())))
                .findFirst();
    }

    @Transactional
    public void updateCustomerCompanyPicture(MultipartFile file, String customerId) {
        CustomerCompany customerCompany = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Empresa cliente não encontrada"));

        if (file == null || file.isEmpty()) {
            throw new OperationNotPermittedException(
                    "Selecione uma imagem para atualizar a identidade visual da empresa");
        }

        String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf('.'));
        String fileKey = storagePath + "/empresas/emp"
                + (customerCompany.getId() < 10 ? "0" + customerCompany.getId() : customerCompany.getId())
                + "/logo"
                + extension;

        if (!extension.equals(".png") && !extension.equals(".jpg") && !extension.equals(".jpeg")) {
            throw new OperationNotPermittedException(
                    "Formato de imagem inválido. Selecione uma imagem no formato PNG, JPG ou JPEG");
        }

        try {
            if (customerCompany.getLogoStatus().equals(LogoStatus.CUSTOM)) {
                Files.delete(Paths.get(customerCompany.getLogoFileName()));
            }

            Files.write(Paths.get(fileKey), file.getBytes());

            customerCompany.setLogoStatus(LogoStatus.CUSTOM);
            customerCompany.setLogoFileName(fileKey);
            customerCompany.setLogoExtension(extension);

        } catch (IOException e) {
            e.printStackTrace();
            throw new OperationNotPermittedException("Erro ao atualizar a identidade visual da empresa");
        }

        repository.save(customerCompany);
    }

    @Transactional
    public void deleteCustomerCompanyPicture(String customerId) {
        CustomerCompany customerCompany = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Empresa cliente não encontrada"));

        if (customerCompany.getLogoStatus() == LogoStatus.DEFAULT) {
            throw new OperationNotPermittedException("A identidade visual da empresa não pode ser removida");
        }

        try {
            Files.delete(Paths.get(customerCompany.getLogoFileName()));
        } catch (IOException e) {
            throw new OperationNotPermittedException("Erro ao remover a identidade visual da empresa");
        }

        customerCompany.setLogoStatus(LogoStatus.DEFAULT);
        customerCompany.setLogoFileName(null);
        customerCompany.setLogoExtension(null);

        repository.save(customerCompany);
    }

    @Transactional
    public void deleteCustomerCompany(String customerId) {
        CustomerCompany customerCompany = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Empresa cliente não encontrada"));

        customerCompany.getUsers().forEach(user -> {
            userJwtTokenRepository.deleteTokenByUserId(user.getId());
        });

        userRepository.deleteAll(customerCompany.getUsers());
        documentRepository.deleteAll(customerCompany.getDocuments());
        notificationAdminRepository.deleteAll(customerCompany.getNotificationsAdmin());
        notificationCustomerRepository.deleteAll(customerCompany.getNotificationsCustomer());
        serviceRequestRepository.deleteAll(customerCompany.getServiceRequests());
        bankRepository.deleteAllByCustomerCompanyId(customerCompany.getId());

        repository.delete(customerCompany);

        try {
            FileUtils.deleteFolderContents(Paths.get(storagePath + "/empresas/emp"
                    + (customerCompany.getId() < 10 ? "0" + customerCompany.getId() : customerCompany.getId())));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Long countAllCustomerCompany() {
        return repository.count();
    }

}
