package com.libera.app.service.requests;

import java.util.List;

import com.libera.app.service.ServiceResponse;
import com.libera.app.service.requests.comment.CommentResponse;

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
    private String customerName;
    private ServiceRequestStatus status;
    private ServiceResponse service;
    private List<CommentResponse> commentList;
}
