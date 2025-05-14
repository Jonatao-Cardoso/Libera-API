package com.libera.app.invoice;

import java.time.LocalDateTime;
import java.util.ArrayList;

import org.springframework.stereotype.Service;

import com.libera.app.article.ArticleMapper;
import com.libera.app.bank.BankMapper;
import com.libera.app.customer.customer.CustomerMapper;
import com.libera.app.invoice.lines.InvoiceLineMapper;
import com.libera.app.invoice.resume.InvoiceResumeMapper;
import com.libera.app.services.B2Service;
import com.libera.app.utils.Base64Converter;

@Service
public class InvoiceMapper {

        public Invoice toEntity(InvoiceRequest request, int number, String invoiceNumber,
                        InvoiceLineMapper invoiceLineMapper, InvoiceResumeMapper invoiceResumeMapper) {
                var invoice = Invoice.builder()
                                .invoiceType(request.getInvoiceType())
                                .observation(request.getObservation())
                                .dueDate(request.getDueDate())
                                .isExternal(request.getIsExternal() != null ? request.getIsExternal() : false)
                                .externalInvoiceNumber(request.getExternalInvoiceNumber())
                                .invoiceDate(LocalDateTime.now())
                                .year(LocalDateTime.now().getYear())
                                .number(number)
                                .invoiceNumber(invoiceNumber)
                                .discountAmount(request.getDiscountAmount())
                                .discountPercentage(request.getDiscountPercentage())
                                .total(request.getTotal())
                                .totalAmount(request.getTotalAmount())
                                .retentionAmount(request.getRetentionAmount())
                                .retentionPercentage(request.getRetentionPercentage())
                                .taxAmount(request.getTaxAmount())
                                .anulationMotive(request.getAnulationMotive() != null
                                                ? request.getAnulationMotive()
                                                : InvoiceAnulationMotive.UNDEFINED)
                                .anulationMotiveDescription(request.getAnulationMotiveDescription() != null
                                                ? request.getAnulationMotiveDescription()
                                                : "")
                                .proformaTransformed(request.getProformaTransformed() != null
                                                ? request.getProformaTransformed()
                                                : false)
                                .faturaTransformedToRecibo(request.getFaturaTransformedToRecibo() != null
                                                ? request.getFaturaTransformedToRecibo()
                                                : false)
                                .faturaTransformedToNota(request.getFaturaTransformedToNota() != null
                                                ? request.getFaturaTransformedToNota()
                                                : false)
                                .moviments(new ArrayList<>())
                                .invoiceStatus(InvoiceStatus.NORMAL)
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

        public InvoiceResponse toResponse(Invoice invoice, B2Service b2Service, ArticleMapper articleMapper,
                        CustomerMapper customerMapper,
                        BankMapper bankMapper, InvoiceLineMapper invoiceLineMapper,
                        InvoiceResumeMapper invoiceResumeMapper) {
                return InvoiceResponse.builder()
                                .id(Base64Converter.numberToBase64(invoice.getId()))
                                .invoiceNumber(invoice.getInvoiceNumber())
                                .observation(invoice.getObservation())
                                .hashMsg(invoice.getHashMsg())
                                .isExternal(invoice.getIsExternal())
                                .externalInvoiceNumber(invoice.getExternalInvoiceNumber())
                                .retention(invoice.getRetention())
                                .retentionAmount(invoice.getRetentionAmount())
                                .retentionPercentage(invoice.getRetentionPercentage())
                                .number(invoice.getNumber())
                                .anulationMotive(invoice.getAnulationMotive())
                                .anulationMotiveDescription(invoice.getAnulationMotiveDescription())
                                .proformaTransformed(invoice.getProformaTransformed())
                                .faturaTransformedToRecibo(invoice.getFaturaTransformedToRecibo())
                                .faturaTransformedToNota(invoice.getFaturaTransformedToNota())
                                .year(invoice.getYear())
                                .invoiceDate(invoice.getInvoiceDate().toLocalDate())
                                .dueDate(invoice.getDueDate())
                                .userWhoCreated(invoice.getCreatedBy().getFullname())
                                .invoiceType(invoice.getInvoiceType())
                                .total(invoice.getTotal())
                                .totalAmount(invoice.getTotalAmount())
                                .taxAmount(invoice.getTaxAmount())
                                .discountAmount(invoice.getDiscountAmount())
                                .discountPercentage(invoice.getDiscountPercentage())
                                .customer(customerMapper.toCustomerResponse(invoice.getCustomer(), b2Service))
                                .bank(bankMapper.toResponse(invoice.getBank()))
                                .lines(invoice.getInvoiceLines().stream()
                                                .map(line -> invoiceLineMapper.toResponse(line, articleMapper,
                                                                b2Service))
                                                .toList())
                                .resumes(invoice.getInvoiceResumes().stream()
                                                .map(resume -> invoiceResumeMapper.toResponse(resume)).toList())
                                .parentInvoice(
                                                invoice.getInvoiceParent() != null
                                                                ? toResponse(invoice.getInvoiceParent(), b2Service,
                                                                                articleMapper, customerMapper,
                                                                                bankMapper, invoiceLineMapper,
                                                                                invoiceResumeMapper)
                                                                : null)
                                .build();
        }

}
