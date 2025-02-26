package com.libera.app.notification.admin;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.notification.NotificationStatus;
import com.libera.app.notification.NotificationTarget;
import com.libera.app.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NotificationAdminResponse {
    private String id;
    private Long idLong;
    private String message;
    private String sentDate;
    private String targetCustomerName;
    private NotificationStatus status;
    private NotificationTarget target;
    private String ownerName;
}
