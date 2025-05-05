package com.libera.app.invoice;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ListaRecibo {
    private String invoiceNumber;
    private String issueDate;
    private BigDecimal totalTax;
    private BigDecimal totalDocument;
}
