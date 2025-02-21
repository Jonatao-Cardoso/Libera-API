package com.libera.app.document.type;

import com.libera.app.document.category.DocumentoCategoryResponse;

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
public class DocumentTypeResponse {
    private String documentTypeId;
    private String name;
    private DocumentoCategoryResponse category;
}
