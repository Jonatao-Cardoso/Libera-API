package com.libera.app.service.requests.comment;

import java.net.MalformedURLException;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.service.requests.ServiceRequest;
import com.libera.app.services.B2Service;
import com.libera.app.utils.Base64Converter;

@Service
public class CommentMapper {
    public CommentResponse toResponse(Comment comment, B2Service b2Service) throws MalformedURLException, B2Exception {
        String documentUrl = null;
        if (comment.getDocumentKey() != null) {
            documentUrl = b2Service.generatePresignedUrl(comment.getDocumentKey()).toString();
        }

        return CommentResponse.builder()
                .id(Base64Converter.numberToBase64(comment.getId()))
                .comment(comment.getComment())
                .createdAt(comment.getDataCriacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .sender(comment.getSender())
                .documentUrl(documentUrl)
                .documentName(comment.getDocumentName())
                .hasDocumentAttached(comment.getHasDocumentAttached())
                .build();
    }

    public Comment toEntity(CommentRequest request, ServiceRequest serviceRequest) {
        return Comment.builder()
                .comment(request.getComment())
                .sender(request.getSender())
                .hasDocumentAttached(false)
                .request(serviceRequest)
                .build();
    }
}
