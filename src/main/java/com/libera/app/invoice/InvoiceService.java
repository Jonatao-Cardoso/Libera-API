package com.libera.app.invoice;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.libera.app.bank.BankRepository;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.customer.customer.CustomerRepository;
import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.invoice.lines.InvoiceLineMapper;
import com.libera.app.invoice.resume.InvoiceResumeMapper;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository repository;
    private final InvoiceMapper mapper;
    private final InvoiceLineMapper lineMapper;
    private final InvoiceResumeMapper invoiceResumeMapper;
    private final InvoiceSequenceRepository sequenceRepository;
    private final BankRepository bankRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public String getNextInvoiceNumber(InvoiceType invoiceType, User user) {
        var sequence = getSequence(user.getCustomerCompany(), LocalDate.now().getYear(), invoiceType, false);
        int nextNumber = sequence.getNextNumber();
        return getInvoiceNumber(invoiceType, nextNumber, LocalDate.now().getYear());
    }

    private InvoiceSequence getSequence(CustomerCompany company, int year, InvoiceType type, boolean save) {
        return sequenceRepository
                .findByCustomerCompanyAndYearAndInvoiceType(company, LocalDate.now().getYear(), type)
                .orElseGet(() -> {
                    InvoiceSequence newSeq = new InvoiceSequence();
                    newSeq.setYear(year);
                    newSeq.setInvoiceType(type);
                    newSeq.setCustomerCompany(company);
                    newSeq.setNextNumber(1);

                    if (save) {
                        sequenceRepository.save(newSeq);
                    }

                    return newSeq;
                });
    }

    private String getInvoiceNumber(InvoiceType type, int number, int year) {
        if (type.equals(InvoiceType.PROFORMA)) {
            return "PP " + year + "/" + String.format("%04d", number);
        } else if (type.equals(InvoiceType.FATURA)) {
            return "FT " + year + "/" + String.format("%04d", number);
        } else if (type.equals(InvoiceType.FATURA_RECIBO)) {
            return "FR " + year + "/" + String.format("%04d", number);
        } else if (type.equals(InvoiceType.RECIBO)) {
            return "RC " + year + "/" + String.format("%04d", number);
        } else {
            return "NC " + year + "/" + String.format("%04d", number);
        }
    }

    @Transactional
    public String createInvoice(InvoiceRequest request, User user) {
        if (request.getInvoiceType() == InvoiceType.PROFORMA && request.getDueDate() == null) {
            throw new EntityNotFoundException("É necessário informar a data de vencimento");
        }

        var sequence = getSequence(user.getCustomerCompany(), LocalDate.now().getYear(), request.getInvoiceType(),
                true);

        int nextNumber = sequence.getNextNumber();

        String invoiceNumber = getInvoiceNumber(request.getInvoiceType(), nextNumber, LocalDate.now().getYear());

        var bank = bankRepository.findById(Base64Converter.base64ToNumber(request.getBankId()))
                .orElseThrow(() -> new EntityNotFoundException("Banco não encontrado"));

        var customer = customerRepository.findById(Base64Converter.base64ToNumber(request.getCustomerId()))
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        var invoice = mapper.toEntity(request, nextNumber, invoiceNumber, lineMapper, invoiceResumeMapper);

        invoice.setCreatedBy(user);
        invoice.setCustomerCompany(user.getCustomerCompany());
        invoice.setCustomer(customer);
        invoice.setBank(bank);
        invoice.setInvoiceDate(LocalDateTime.now());
        invoice.setDueDate(request.getDueDate());

        repository.save(invoice);

        sequence.setNextNumber(nextNumber + 1);
        sequenceRepository.save(sequence);

        return Base64Converter.numberToBase64(invoice.getId());
    }

}
