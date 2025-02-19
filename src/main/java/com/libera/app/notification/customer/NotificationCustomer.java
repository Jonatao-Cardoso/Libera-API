package com.libera.app.notification.customer;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.notification.NotificationStatus;
import com.libera.app.notification.NotificationTarget;
import com.libera.app.notification.admin.NotificationAdmin;
import com.libera.app.user.User;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "notifications_customer")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class NotificationCustomer extends BaseEntity {
    @Column(columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    private NotificationTarget target;
    @Enumerated(EnumType.STRING)
    private NotificationStatus status;
    
    @ManyToOne
    @JoinColumn(name = "customer_company_id")
    private CustomerCompany customerCompany;

    @ManyToOne
    @JoinColumn(name = "notification_admin_id")
    private NotificationAdmin notificationAdmin;

}

