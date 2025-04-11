package com.libera.app.invoice.resume;

import org.springframework.stereotype.Service;

import com.libera.app.invoice.Invoice;

@Service
public class InvoiceResumeMapper {
    public InvoiceResume toEntity(InvoiceResumeRequest request, Invoice invoice) {
        return InvoiceResume.builder()
                .taxa(request.getTaxa())
                .incidencia(request.getIncidencia())
                .imposto(request.getImposto())
                .descricao(request.getDescricao())
                .invoice(invoice)
                .build();
    }

    public InvoiceResumeResponse toResponse(InvoiceResume resume) {
        return InvoiceResumeResponse.builder()
                .descricao(resume.getDescricao())
                .imposto(resume.getImposto())
                .incidencia(resume.getIncidencia())
                .taxa(resume.getTaxa())
                .build();
    }
}
