package com.libera.app.service.requests.comment;

import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.libera.app.service.requests.ServiceRequest;
import com.libera.app.utils.Base64Converter;

@Service
public class CommentMapper {

    @Value("${application.backend.url}")
    private String backendUrl;

    public CommentResponse toResponse(Comment comment) {
        String documentUrl = null;

        if (comment.getDocumentKey() != null && comment.getHasDocumentAttached()) {
            documentUrl = backendUrl + "/public/documents/download?file=" + comment.getDocumentKey()
                    + "&documentName=" + comment.getDocumentName();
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
