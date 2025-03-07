package com.libera.app.service.requests;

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
public class ServiceStatusResponse {
    private long totalCompleted;
    private long totalCancelled;
    private long totalInProgress;
    private long totalOverdue;
    private long totalRequested;
}
