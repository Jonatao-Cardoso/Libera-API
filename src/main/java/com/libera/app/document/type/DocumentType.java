package com.libera.app.document.type;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.document.category.DocumentCategory;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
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

    @Builder.Default
    @ManyToMany(mappedBy = "allowedDocumentTypes")
    @JsonIgnore
    private Set<CustomerCompany> customerCompanies = new HashSet<>();
}
