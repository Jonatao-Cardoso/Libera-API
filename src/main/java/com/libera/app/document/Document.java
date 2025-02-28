package com.libera.app.document;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.document.type.DocumentType;
import com.libera.app.user.User;
import com.libera.app.utils.BaseEntity;
import com.libera.app.year.ExerciseYear;

import jakarta.persistence.Column;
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
@Table(name = "documents")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Document extends BaseEntity{
    @Column(unique = true)
    private String name;
    private String documentKey;
    private int documentoMonth;
    private int documentYear;

    @ManyToOne
    @JoinColumn(name = "exercise_year_id", nullable = true)
    private ExerciseYear exerciseYear;

    @ManyToOne
    @JoinColumn(name = "document_type_id", nullable = false)
    private DocumentType documentType;

    @ManyToOne
    @JoinColumn(name = "customer_company_id", nullable = false)
    @JsonIgnore
    private CustomerCompany customerCompany;

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;
}
