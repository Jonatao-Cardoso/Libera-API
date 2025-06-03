package com.libera.app.notification;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.libera.app.notification.admin.NotificationAdminResponse;
import com.libera.app.notification.customer.NotificationCustomerResponse;
import com.libera.app.user.User;
import com.resend.core.exception.ResendException;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/notifications")
@RequiredArgsConstructor
@Tag(name = "Notificações", description = "API para as notificações dos clientes")
public class NotificationController {

    private final NotificationService service;

    @PostMapping
    public ResponseEntity<String> createNotification(@RequestBody @Valid NotificationRequest request,
            @AuthenticationPrincipal User user) throws ResendException {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createNotification(request, user));
    }

    @GetMapping("/admin")
    public ResponseEntity<List<NotificationAdminResponse>> getAllAdminNotifications() {
        return ResponseEntity.ok(service.getAllAdminNotifications());
    }

    @GetMapping("/admin/target")
    public ResponseEntity<List<NotificationAdminResponse>> getAllAdminNotificationsByTarget(
            @RequestParam("target") NotificationTarget target) {
        return ResponseEntity.ok(service.getAllAdminNotificationsByTarget(target));
    }

    @GetMapping("/admin/target/date-interval")
    public ResponseEntity<List<NotificationAdminResponse>> getAllAdminNotificationsByTargetAndDateInterval(
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @RequestParam("target") NotificationTarget target) {
        return ResponseEntity.ok(service.getAllAdminNotificationsByTargetAndDateInterval(start, end, target));
    }

    @GetMapping("/admin/date-interval")
    public ResponseEntity<List<NotificationAdminResponse>> getAllAdminNotificationsByDateInterval(
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end) {
        return ResponseEntity.ok(service.getAllAdminNotificationsByDateInterval(start, end));
    }

    @DeleteMapping("/admin/delete/{notificationId}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteAdminNotification(@PathVariable("notificationId") String notificationId) {
        service.deleteAdminNotification(notificationId);
    }

    @GetMapping("/company")
    public ResponseEntity<List<NotificationCustomerResponse>> getAllCompanyNotifications(
            @RequestParam(name = "status", required = true, defaultValue = "UNREAD") NotificationStatus status,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getAllCompanyNotifications(status, user));
    }

    @PatchMapping("/company/status/change")
    @ResponseStatus(HttpStatus.OK)
    public void changeNotificationStatus(
            @RequestParam(name = "status", required = true, defaultValue = "UNREAD") NotificationStatus status,
            @RequestParam("notificationId") String notificationId) {
        service.changeNotificationStatus(notificationId, status);
    }

    @GetMapping("/{notificationId}")
    public ResponseEntity<NotificationAdminResponse> getOneNotification(
            @PathVariable("notificationId") String notificationId) {
        return ResponseEntity.ok(service.getOneNotification(notificationId));
    }

}
