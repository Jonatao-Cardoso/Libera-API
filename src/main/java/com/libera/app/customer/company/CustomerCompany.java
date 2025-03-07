package com.libera.app.customer.company;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.libera.app.customer.LogoStatus;
import com.libera.app.document.Document;
import com.libera.app.document.type.DocumentType;
import com.libera.app.notification.admin.NotificationAdmin;
import com.libera.app.notification.customer.NotificationCustomer;
import com.libera.app.service.requests.ServiceRequest;
import com.libera.app.user.User;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "customer_company")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class CustomerCompany extends BaseEntity {

    private String companyName;
    @Column(unique = true)
    private String companyNif;
    private String companyAddress;
    private LocalDate foundationDate;
    private BigDecimal companyCapital;
    private String comercialCertificate;
    private String taxOffice;
    private int numberOfEmployees;
    private String mainActivity;

    @Enumerated(EnumType.STRING)
    private TaxRegime taxRegime;
    @Enumerated(EnumType.STRING)
    private LogoStatus logoStatus;

    private String logoFileName;
    private String logoExtension;

    @OneToMany(mappedBy = "customerCompany")
    @JsonIgnore
    private List<User> users;

    @OneToMany(mappedBy = "customerCompany")
    private List<Document> documents;

    @OneToMany(mappedBy = "customerCompany")
    private List<ServiceRequest> serviceRequests;

    @OneToMany(mappedBy = "customerCompany")
    private List<NotificationAdmin> notificationsAdmin;
    @OneToMany(mappedBy = "customerCompany")
    private List<NotificationCustomer> notificationsCustomer;

    @Builder.Default
    @ManyToMany
    @JoinTable(name = "company_document_type", // Nome da tabela intermediária
            joinColumns = @JoinColumn(name = "customer_company_id"), // FK da Empresa
            inverseJoinColumns = @JoinColumn(name = "document_type_id") // FK do TipoDocumento
    )
    private Set<DocumentType> allowedDocumentTypes = new HashSet<>();

}
