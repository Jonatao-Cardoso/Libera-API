package com.libera.app.invoice;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.libera.app.invoice.lines.InvoiceLineMapper;
import com.libera.app.invoice.resume.InvoiceResumeMapper;

@Service
public class InvoiceMapper {

        public Invoice toEntity(InvoiceRequest request, int number, String invoiceNumber,
                        InvoiceLineMapper invoiceLineMapper, InvoiceResumeMapper invoiceResumeMapper) {
                var invoice = Invoice.builder()
                                .invoiceType(request.getInvoiceType())
                                .observation(request.getObservation())
                                .dueDate(request.getDueDate())
                                .invoiceDate(LocalDateTime.now())
                                .year(LocalDateTime.now().getYear())
                                .number(number)
                                .invoiceNumber(invoiceNumber)
                                .discountAmount(request.getDiscountAmount())
                                .discountPercentage(request.getDiscountPercentage())
                                .total(request.getTotal())
                                .totalAmount(request.getTotalAmount())
                                .taxAmount(request.getTaxAmount())
                                .build();

                invoice.setInvoiceLines(
                                request.getLines().stream()
                                                .map(line -> invoiceLineMapper.toEntity(line, invoice))
                                                .toList());

                invoice.setInvoiceResumes(
                                request.getResumes().stream()
                                                .map(resume -> invoiceResumeMapper.toEntity(resume, invoice))
                                                .toList());

                return invoice;
        }

}
