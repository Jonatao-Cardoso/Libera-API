package com.libera.app.notification;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.libera.app.notification.admin.NotificationAdmin;
import com.libera.app.notification.admin.NotificationAdminResponse;
import com.libera.app.notification.customer.NotificationCustomer;
import com.libera.app.notification.customer.NotificationCustomerResponse;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

@Service
public class NotificationMapper {

    public NotificationAdmin toNotificationAdmin(NotificationRequest request, User owner) {
        return NotificationAdmin.builder().message(request.getMessage()).status(NotificationStatus.UNREAD)
                .target(request.getTarget()).owner(owner).build();
    }

    public NotificationCustomer toNotificationCustomer(NotificationRequest request) {
        return NotificationCustomer.builder().message(request.getMessage()).status(NotificationStatus.UNREAD)
                .target(request.getTarget()).build();
    }

    public NotificationAdminResponse toAdminResponse(NotificationAdmin notification) {
        return NotificationAdminResponse.builder().id(Base64Converter.numberToBase64(notification.getId()))
                .idLong(notification.getId())
                .message(notification.getMessage())
                .sentDate(notification.getDataCriacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .target(notification.getTarget()).status(notification.getStatus())
                .ownerName(notification.getOwner().getFullname())
                .targetCustomerName(
                        notification.getCustomerCompany() != null ? notification.getCustomerCompany().getCompanyName()
                                : null)
                .build();
    }

    public NotificationCustomerResponse toCustomerResponse(NotificationCustomer notification) {
        return NotificationCustomerResponse.builder().id(Base64Converter.numberToBase64(notification.getId()))
                .message(notification.getMessage())
                .sentDate(notification.getDataCriacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .target(notification.getTarget()).status(notification.getStatus())
                .build();
    }
}
