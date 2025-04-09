package com.libera.app.invoice;

import java.time.LocalDate;
import java.util.List;

import com.libera.app.bank.BankResponse;
import com.libera.app.customer.customer.CustomerResponse;
import com.libera.app.invoice.lines.InvoiceLineResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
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
public class InvoiceResponse {
    private Long id;
    private String invoiceNumber;
    private String observation;
    private String hashMsg;
    private String referente;
    private int number;
    private int year;
    private LocalDate invoiceDate;
    private LocalDate dueDate;
    private String userWhoCreated;
    private InvoiceType invoiceType;

    private BankResponse bank;
    private CustomerResponse customer;
    private List<InvoiceLineResponse> lines;
}
