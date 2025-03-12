package com.libera.app.accounting_entry;

import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "accounting_entries")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class AccountingEntry extends BaseEntity {

    @Enumerated(EnumType.STRING)
    private MovimentType type;

    private String fileName;
    private String attachmentFileKey;
    @Column(columnDefinition = "TEXT")
    private String description;

    

}
