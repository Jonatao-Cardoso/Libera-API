package com.libera.app.notification;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.customer.company.CustomerCompanyRepository;
import com.libera.app.email.EmailService;
import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.exceptions.OperationNotPermittedException;
import com.libera.app.notification.admin.NotificationAdmin;
import com.libera.app.notification.admin.NotificationAdminRepository;
import com.libera.app.notification.admin.NotificationAdminResponse;
import com.libera.app.notification.customer.NotificationCustomer;
import com.libera.app.notification.customer.NotificationCustomerRepository;
import com.libera.app.notification.customer.NotificationCustomerResponse;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;
import com.resend.core.exception.ResendException;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationAdminRepository notificationAdminRepository;
    private final NotificationCustomerRepository notificationCustomerRepository;
    private final CustomerCompanyRepository customerCompanyRepository;
    private final NotificationMapper mapper;
    private final EmailService emailService;

    @Transactional
    public String createNotification(NotificationRequest request, User user) throws ResendException {
        NotificationAdmin notificationAdmin = mapper.toNotificationAdmin(request, user);
        NotificationCustomer notificationCustomer = null;

        if (request.getTarget() == NotificationTarget.SINGLE) {
            if (request.getCustomerCompanyId() != null && !request.getCustomerCompanyId().equals("")) {
                CustomerCompany company = customerCompanyRepository
                        .findById(Base64Converter.base64ToNumber(request.getCustomerCompanyId()))
                        .orElseThrow(() -> new EntityNotFoundException("Empresa cliente não encontrada"));

                var adminUser = company.getUsers()
                        .stream()
                        .filter(user_ -> user_.getRoles()
                                .stream()
                                .anyMatch(role -> role.getName().equals("ADMIN")))
                        .findFirst()
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Usuário administrador não encontrado"));

                notificationAdmin.setCustomerCompany(company);
                notificationAdminRepository.save(notificationAdmin);

                notificationCustomer = mapper.toNotificationCustomer(request);
                notificationCustomer.setCustomerCompany(company);
                notificationCustomer.setNotificationAdmin(notificationAdmin);
                notificationCustomerRepository.save(notificationCustomer);

                emailService.sendEmail(Arrays.asList(adminUser.getEmail()), "Nova Notificação", "notification",
                        Map.of("fullname", adminUser.getFullname(), "companyName", company.getCompanyName()));
            } else {
                throw new OperationNotPermittedException("Selecione o cliente que vai receber a notificação");
            }
        } else {
            notificationAdminRepository.save(notificationAdmin);

            List<CustomerCompany> companies = customerCompanyRepository.findAll();

            if (!companies.isEmpty()) {
                for (var company : companies) {
                    var adminUser = company.getUsers()
                            .stream()
                            .filter(user_ -> user_.getRoles()
                                    .stream()
                                    .anyMatch(role -> role.getName().equals("ADMIN")))
                            .findFirst()
                            .orElseThrow(() -> new EntityNotFoundException(
                                    "Usuário administrador não encontrado"));

                    notificationCustomer = mapper.toNotificationCustomer(request);
                    notificationCustomer.setCustomerCompany(company);
                    notificationCustomer.setNotificationAdmin(notificationAdmin);
                    notificationCustomerRepository.save(notificationCustomer);

                    emailService.sendEmail(Arrays.asList(adminUser.getEmail()), "Nova Notificação", "notification",
                            Map.of("fullname", adminUser.getFullname(), "companyName", company.getCompanyName()));

                }
            } else {
                throw new OperationNotPermittedException("Ainda não existem empresas clientes criadas");
            }
        }

        return Base64Converter.numberToBase64(notificationAdmin.getId());

    }

    public List<NotificationAdminResponse> getAllAdminNotifications() {
        return notificationAdminRepository.findAll().stream().map(mapper::toAdminResponse).toList();
    }

    public List<NotificationAdminResponse> getAllAdminNotificationsByTarget(NotificationTarget target) {
        return notificationAdminRepository.findAllByTarget(target).stream().map(mapper::toAdminResponse).toList();
    }

    public List<NotificationAdminResponse> getAllAdminNotificationsByDateInterval(LocalDate start, LocalDate end) {
        return notificationAdminRepository
                .findAllByDateInterval(start, end)
                .stream().map(mapper::toAdminResponse).toList();
    }

    @Transactional
    public void deleteAdminNotification(String notificationId) {
        NotificationAdmin notification = notificationAdminRepository
                .findById(Base64Converter.base64ToNumber(notificationId))
                .orElseThrow(() -> new EntityNotFoundException("Notificação não encontrada"));

        notificationCustomerRepository.deleteAllByNotificationAdmin(notification);
        notificationAdminRepository.delete(notification);
    }

    public List<NotificationCustomerResponse> getAllCompanyNotifications(NotificationStatus status,
            User user) {

        return notificationCustomerRepository
                .findAllByCustomerCompanyAndStatus(user.getCustomerCompany(), status)
                .stream().map(mapper::toCustomerResponse).toList();
    }

    @Transactional
    public void changeNotificationStatus(String notificationId, NotificationStatus status) {
        NotificationCustomer notification = notificationCustomerRepository
                .findById(Base64Converter.base64ToNumber(notificationId))
                .orElseThrow(() -> new EntityNotFoundException("Notificação não encontrada"));

        notification.setStatus(status);

        if (notification.getTarget() == NotificationTarget.SINGLE) {
            NotificationAdmin notificationAdmin = notification.getNotificationAdmin();
            notificationAdmin.setStatus(status);
            notificationAdminRepository.save(notificationAdmin);
        }

        notificationCustomerRepository.save(notification);
    }

    public NotificationAdminResponse getOneNotification(String notificationId) {
        NotificationAdmin notification = notificationAdminRepository
                .findById(Base64Converter.base64ToNumber(notificationId))
                .orElseThrow(() -> new EntityNotFoundException("Notificação não encontrada"));

        return mapper.toAdminResponse(notification);
    }

    public List<NotificationAdminResponse> getAllAdminNotificationsByTargetAndDateInterval(LocalDate start,
            LocalDate end,
            NotificationTarget target) {
        return notificationAdminRepository
                .findAllByTargetAndDateInterval(start, end, target)
                .stream().map(mapper::toAdminResponse).toList();
    }
}
