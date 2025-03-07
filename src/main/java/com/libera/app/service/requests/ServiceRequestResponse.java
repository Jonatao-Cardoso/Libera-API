package com.libera.app.service.requests;

import com.libera.app.service.ServiceResponse;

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
public class ServiceRequestResponse {
    private Long idLong;
    private String requestId;
    private String fileName;
    private String createdAt;
    private String comments;
    private ServiceRequestStatus status;
    private ServiceResponse service;
}
