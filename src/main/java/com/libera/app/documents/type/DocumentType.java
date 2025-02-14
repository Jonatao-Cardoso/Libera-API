package com.libera.app.documents.type;

import com.libera.app.documents.category.DocumentCategory;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "document_type")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class DocumentType extends BaseEntity {
    private String name;

    @ManyToOne
    @JoinColumn(name = "document_category_id", nullable = false)
    private DocumentCategory documentCategory;
}
