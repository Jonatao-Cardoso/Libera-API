package com.libera.app.service.requests.comment;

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
public class CommentResponse {

    private String id;
    private String comment;
    private String createdAt;
    private CommentSender sender;
    private String documentUrl;
    private String documentName;
    private Boolean hasDocumentAttached;

}
