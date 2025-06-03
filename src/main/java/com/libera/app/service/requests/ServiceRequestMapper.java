package com.libera.app.service.requests;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import org.springframework.stereotype.Service;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.service.SService;
import com.libera.app.service.ServiceMapper;
import com.libera.app.service.requests.comment.CommentMapper;
import com.libera.app.utils.Base64Converter;

@Service
public class ServiceRequestMapper {

        public ServiceRequest toEntity(ServiceRequestRequest request, SService service,
                        CustomerCompany customerCompany) {
                return ServiceRequest.builder()
                                .service(service)
                                .customerCompany(customerCompany)
                                .status(ServiceRequestStatus.REQUESTED)
                                .comments(request.getComments())
                                .commentList(new ArrayList<>())
                                .build();
        }

        public ServiceRequestResponse toResponse(ServiceRequest serviceRequest, ServiceMapper serviceMapper,
                        CommentMapper commentMapper) {
                return ServiceRequestResponse.builder()
                                .idLong(serviceRequest.getId())
                                .customerName(serviceRequest.getCustomerCompany().getCompanyName())
                                .requestId(Base64Converter.numberToBase64(serviceRequest.getId()))
                                .comments(serviceRequest.getComments())
                                .fileName(serviceRequest.getFileName())
                                .status(serviceRequest.getStatus())
                                .createdAt(serviceRequest.getDataCriacao()
                                                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                                .service(serviceMapper.toServiceResponse(serviceRequest.getService()))
                                .commentList(serviceRequest.getCommentList().stream()
                                                .map(comment -> commentMapper.toResponse(comment))
                                                .toList())
                                .build();
        }
}
