package com.libera.app.notification.customer;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.notification.NotificationStatus;
import com.libera.app.notification.admin.NotificationAdmin;

public interface NotificationCustomerRepository extends JpaRepository<NotificationCustomer, Long> {
    void deleteAllByNotificationAdmin(NotificationAdmin notification);
    List<NotificationCustomer> findAllByCustomerCompanyAndStatus(CustomerCompany company, NotificationStatus status);
}