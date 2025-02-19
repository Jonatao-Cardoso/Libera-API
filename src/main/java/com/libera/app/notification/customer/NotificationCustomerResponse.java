package com.libera.app.notification.customer;

import com.libera.app.notification.NotificationStatus;
import com.libera.app.notification.NotificationTarget;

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
public class NotificationCustomerResponse {
    private String id;
    private String message;
    private String sentDate;
    private NotificationStatus status;
    private NotificationTarget target;
}
