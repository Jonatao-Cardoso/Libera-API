package com.libera.app.service.requests.comment;

import com.libera.app.service.requests.ServiceRequest;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "services_requests_comments")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Comment extends BaseEntity {

    @Enumerated(EnumType.STRING)
    private CommentSender sender;
    private String comment;

    private Boolean hasDocumentAttached;
    private String documentName;
    private String documentKey;

    @ManyToOne
    @JoinColumn(name = "service_request_id")
    private ServiceRequest request;
}
