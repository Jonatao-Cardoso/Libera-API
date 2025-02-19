package com.libera.app.notification;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class NotificationRequest {
    private String message;
    @NotNull(message = "Selecione o destino da notificação")
    private NotificationTarget target;
    private String customerCompanyId;
}
