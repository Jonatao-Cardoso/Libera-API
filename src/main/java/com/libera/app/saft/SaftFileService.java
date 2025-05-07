package com.libera.app.saft;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import org.springframework.stereotype.Service;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.article.Article;
import com.libera.app.article.ArticleRepository;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.customer.customer.Customer;
import com.libera.app.customer.customer.CustomerRepository;
import com.libera.app.invoice.Invoice;
import com.libera.app.invoice.InvoiceRepository;
import com.libera.app.invoice.InvoiceType;
import com.libera.app.invoice.InvoiceStatus;
import com.libera.app.invoice.lines.InvoiceLine;
import com.libera.app.services.B2Service;
import com.libera.app.user.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SaftFileService {

        private final InvoiceRepository invoiceRepository;
        private final CustomerRepository customerRepository;
        private final ArticleRepository articleRepository;
        private final B2Service b2Service;

        public String EscreverXml(SaftRequest request, User user) throws IOException, XMLStreamException, B2Exception {

                CustomerCompany company = user.getCustomerCompany();
                String fileName = company.getCompanyNif();

                String abbreviatedMonthStart = request.getStart().getMonth().getDisplayName(TextStyle.SHORT,
                                Locale.getDefault());
                String abbreviatedMonthEnd = request.getEnd().getMonth().getDisplayName(TextStyle.SHORT,
                                Locale.getDefault());

                fileName += "_SAFT-AO";

                if (request.getStart().getMonth() == request.getEnd().getMonth()
                                && request.getStart().getYear() == request.getEnd().getYear()) {
                        fileName += "-" + request.getStart().getYear() + "_" + abbreviatedMonthStart + "_"
                                        + request.getStart().getDayOfMonth() + " a " + request.getEnd().getDayOfMonth();
                } else {
                        fileName += "-" + request.getStart().getYear() + "_" + abbreviatedMonthStart + "_"
                                        + request.getStart().getDayOfMonth() + " a " + request.getEnd().getYear() + "_"
                                        + abbreviatedMonthEnd + "_" + request.getEnd().getDayOfMonth();
                }

                fileName += ".xml";

                // Configurar o escritor StAX
                XMLOutputFactory xmlOutputFactory = XMLOutputFactory.newInstance();
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                XMLStreamWriter writer = xmlOutputFactory.createXMLStreamWriter(byteArrayOutputStream, "UTF-8");

                // Escrever declaração XML
                writer.writeStartDocument("UTF-8", "1.0");

                // Escrever elemento raiz com namespaces
                writer.writeStartElement("AuditFile");
                writer.writeDefaultNamespace("urn:OECD:StandardAuditFile-Tax:AO_1.01_01");
                writer.writeNamespace("xsi", "http://www.w3.org/2001/XMLSchema-instance");

                // Header
                writer.writeStartElement("Header");
                writeElement(writer, "AuditFileVersion", "1.01_01");
                writeElement(writer, "CompanyID", company.getCompanyName());
                writeElement(writer, "TaxRegistrationNumber", company.getCompanyNif());
                writeElement(writer, "TaxAccountingBasis", "F");
                writeElement(writer, "CompanyName", company.getCompanyName());

                writer.writeStartElement("CompanyAddress");
                writeElement(writer, "AddressDetail", company.getCompanyAddress());
                writeElement(writer, "City", "LUANDA");
                writeElement(writer, "Province", "LUANDA");
                writeElement(writer, "Country", "AO");
                writer.writeEndElement(); // CompanyAddress

                writeElement(writer, "FiscalYear", String.valueOf(request.getStart().getYear()));
                writeElement(writer, "StartDate", request.getStart().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                writeElement(writer, "EndDate", request.getEnd().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                writeElement(writer, "CurrencyCode", "AOA");
                writeElement(writer, "DateCreated", LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                writeElement(writer, "TaxEntity", "GLOBAL");
                writeElement(writer, "ProductCompanyTaxID", company.getCompanyNif());
                writeElement(writer, "SoftwareValidationNumber", "371/AGT/2022");
                writeElement(writer, "ProductID", "Libera/Data Cloud");
                writeElement(writer, "ProductVersion", "1.0.0");
                writeElement(writer, "Telephone", "999000000");
                writeElement(writer, "Email", "exemplo@mail.com");
                writer.writeEndElement(); // Header

                // MasterFiles
                writer.writeStartElement("MasterFiles");

                // Customers
                for (Customer customer : customerRepository.findAllCustomersByCompany(company.getId())) {
                        writer.writeStartElement("Customer");
                        writeElement(writer, "CustomerID", customer.getId().toString());
                        writeElement(writer, "AccountID", "Desconhecido");
                        writeElement(writer, "CustomerTaxID", customer.getNif());
                        writeElement(writer, "CompanyName", customer.getName());

                        writer.writeStartElement("BillingAddress");
                        writeElement(writer, "AddressDetail", customer.getAddress());
                        writeElement(writer, "City", "LUANDA");
                        writeElement(writer, "PostalCode", "Desconhecido");
                        writeElement(writer, "Province", "LUANDA");
                        writeElement(writer, "Country", "AO");
                        writer.writeEndElement(); // BillingAddress

                        writeElement(writer, "Telephone", String.valueOf(customer.getPhone()));
                        writeElement(writer, "Email", customer.getEmail());
                        writeElement(writer, "SelfBillingIndicator", "0");
                        writer.writeEndElement(); // Customer
                }

                // Products
                for (Article article : articleRepository.findAllByCustomerCompanyId(company.getId())) {
                        writer.writeStartElement("Product");
                        writeElement(writer, "ProductType", "P"); // Perguntar ao Heitor Sobre Essa Linha
                        writeElement(writer, "ProductCode", article.getId().toString());
                        writeElement(writer, "ProductGroup", "SERVIÇOS");
                        writeElement(writer, "ProductDescription", limitar(article.getName()));
                        writeElement(writer, "ProductNumberCode", String.format("%08d", article.getId()));
                        writer.writeEndElement(); // Product
                }

                // TaxTable
                writer.writeStartElement("TaxTable");

                writer.writeStartElement("TaxTableEntry");
                writeElement(writer, "TaxType", "IVA");
                writeElement(writer, "TaxCode", "NOR");
                writeElement(writer, "Description", "Normal");
                writeElement(writer, "TaxPercentage", "14.0000");
                writer.writeEndElement(); // TaxTableEntry

                writer.writeStartElement("TaxTableEntry");
                writeElement(writer, "TaxType", "IVA");
                writeElement(writer, "TaxCode", "NOR");
                writeElement(writer, "Description", "Normal");
                writeElement(writer, "TaxPercentage", "7.0000");
                writer.writeEndElement(); // TaxTableEntry

                writer.writeStartElement("TaxTableEntry");
                writeElement(writer, "TaxType", "IVA");
                writeElement(writer, "TaxCode", "NOR");
                writeElement(writer, "Description", "Normal");
                writeElement(writer, "TaxPercentage", "5.0000");
                writer.writeEndElement(); // TaxTableEntry

                writer.writeStartElement("TaxTableEntry");
                writeElement(writer, "TaxType", "IVA");
                writeElement(writer, "TaxCode", "OUT");
                writeElement(writer, "Description", "IVA - Regime de Exclusão");
                writeElement(writer, "TaxPercentage", "0.0000");
                writer.writeEndElement(); // TaxTableEntry

                writer.writeStartElement("TaxTableEntry");
                writeElement(writer, "TaxType", "IVA");
                writeElement(writer, "TaxCode", "ISE");
                writeElement(writer, "Description", "Transmissão de bens e serviços não sujeita");
                writeElement(writer, "TaxPercentage", "0");
                writer.writeEndElement(); // TaxTableEntry

                writer.writeEndElement(); // TaxTable
                writer.writeEndElement(); // MasterFiles

                // SourceDocuments
                writer.writeStartElement("SourceDocuments");

                List<Invoice> salesInvoices = invoiceRepository.findAllSalesInvoicesByTypeAndCompanyIdAndPeriod(
                                company.getId(), request.getStart(), request.getEnd());

                if (!salesInvoices.isEmpty()) {
                        // SalesInvoices
                        writer.writeStartElement("SalesInvoices");

                        SalesInvoiceTotals totals = invoiceRepository
                                        .getSalesInvoicesTotalDebitAndCreditByCompanyIdAndPeriod(
                                                        company.getId(),
                                                        request.getStart(),
                                                        request.getEnd());

                        writeElement(writer, "NumberOfEntries",
                                        invoiceRepository.countSalesInvoicesByTypeAndCompanyIdAndPeriod(
                                                        company.getId(), request.getStart(), request.getEnd())
                                                        .toString());
                        writeElement(writer, "TotalDebit", totals.getTotalDebit().toString());
                        writeElement(writer, "TotalCredit", totals.getTotalCredit().toString());

                        for (Invoice invoice : salesInvoices) {

                                String invoiceNo = invoice.getInvoiceNumber();

                                writer.writeStartElement("Invoice");
                                writeElement(writer, "InvoiceNo", invoiceNo);

                                writer.writeStartElement("DocumentStatus");
                                writeElement(writer, "InvoiceStatus",
                                                invoice.getInvoiceStatus().equals(InvoiceStatus.ANULLED) ? "A" : "N");
                                writeElement(writer, "InvoiceStatusDate", invoice.getInvoiceDate().toString());
                                writeElement(writer, "SourceID", null); // Perguntar ao Heitor Sobre Essa Linha
                                writeElement(writer, "SourceBilling", "P");
                                writer.writeEndElement(); // DocumentStatus

                                writeElement(writer, "Hash", invoice.getHashMsg());
                                writeElement(writer, "HashControl", "1");
                                writeElement(writer, "Period", invoice.getInvoiceDate().getMonthValue() + "");
                                writeElement(writer, "InvoiceDate",
                                                invoice.getInvoiceDate()
                                                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                                writeElement(writer, "InvoiceType", getInvoiceNumber(invoice.getInvoiceType()));

                                writer.writeStartElement("SpecialRegimes");
                                writeElement(writer, "SelfBillingIndicator", "0");
                                writeElement(writer, "CashVATSchemeIndicator", "0");
                                writeElement(writer, "ThirdPartiesBillingIndicator", "0");
                                writer.writeEndElement(); // SpecialRegimes

                                writeElement(writer, "SourceID", null); // Perguntar ao Heitor Sobre Essa Linha
                                writeElement(writer, "SystemEntryDate",
                                                invoice.getInvoiceDate()
                                                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                                writeElement(writer, "CustomerID", invoice.getCustomer().getId().toString());

                                Integer index = 1;

                                for (InvoiceLine line : invoice.getInvoiceLines()) {

                                        writer.writeStartElement("Line");
                                        writeElement(writer, "LineNumber", index.toString());

                                        writeElement(writer, "ProductCode", line.getArticle().getId().toString());
                                        writeElement(writer, "ProductDescription",
                                                        limitar(line.getArticle().getDescription()));
                                        writeElement(writer, "Quantity", line.getQuantity().toString());
                                        writeElement(writer, "UnitOfMeasure", "UN");
                                        writeElement(writer, "UnitPrice", line.getArticle().getPrice().toString());
                                        writeElement(writer, "TaxPointDate",
                                                        invoice.getInvoiceDate().format(
                                                                        DateTimeFormatter.ofPattern("yyyy-MM-dd")));

                                        if (invoice.getInvoiceType().equals(InvoiceType.NOTA_CREDITO)) {
                                                writer.writeStartElement("References");
                                                writeElement(writer, "Reference",
                                                                invoice.getInvoiceParent().getInvoiceNumber());
                                                writer.writeEndElement(); // References
                                        }

                                        writeElement(writer, "Description",
                                                        limitar(line.getArticle().getDescription()));
                                        if (invoice.getInvoiceType().equals(InvoiceType.NOTA_CREDITO)) {
                                                writeElement(writer, "DebitAmount",
                                                                line.getArticle().getPrice()
                                                                                .multiply(BigDecimal.valueOf(
                                                                                                line.getQuantity()))
                                                                                .toString());
                                        } else {
                                                writeElement(writer, "CreditAmount",
                                                                line.getArticle().getPrice()
                                                                                .multiply(BigDecimal.valueOf(
                                                                                                line.getQuantity()))
                                                                                .toString());
                                        }

                                        if (line.getIvaIncluded()) {
                                                writer.writeStartElement("Tax");
                                                writeElement(writer, "TaxType", "IVA");
                                                writeElement(writer, "TaxCountryRegion", "AO");
                                                writeElement(writer, "TaxCode", "NOR");
                                                writeElement(writer, "TaxPercentage",
                                                                line.getIva_percentage().toString());
                                                writer.writeEndElement(); // Tax
                                                writeElement(writer, "SettlementAmount", "0");
                                        } else {
                                                writer.writeStartElement("Tax");
                                                writeElement(writer, "TaxType", "IVA");
                                                writeElement(writer, "TaxCountryRegion", "AO");
                                                writeElement(writer, "TaxCode", "ISE");
                                                writeElement(writer, "TaxPercentage", "0.0000");
                                                writer.writeEndElement(); // Tax
                                                writeElement(writer, "TaxExemptionReason", line.getMotive_exclusion());
                                                writeElement(writer, "TaxExemptionCode",
                                                                line.getArticle().getTypeOfTax().getCodigo());
                                                writeElement(writer, "SettlementAmount", "0.0000");
                                        }

                                        writer.writeEndElement(); // Line
                                        index++;
                                }

                                BigDecimal total = invoice.getTotal().subtract(
                                                invoice.getDiscountPercentage() != null ? invoice.getDiscountAmount()
                                                                : BigDecimal.ZERO);

                                writer.writeStartElement("DocumentTotals");
                                writeElement(writer, "TaxPayable", invoice.getTaxAmount().toString());
                                writeElement(writer, "NetTotal", total.toString());
                                writeElement(writer, "GrossTotal", total.add(invoice.getTaxAmount()).toString());
                                writer.writeEndElement(); // DocumentTotals

                                writer.writeEndElement(); // Invoice
                        }

                        writer.writeEndElement(); // SalesInvoices
                }

                // WorkingDocuments
                writer.writeStartElement("WorkingDocuments");

                List<Invoice> workingDocs = invoiceRepository.findAllWorkingDocsByCompanyIdAndPeriod(
                                company.getId(), request.getStart(), request.getEnd());

                WorkingDocsTotals totals = invoiceRepository
                                .getWorkingDocsTotalCreditByCompanyIdAndPeriod(
                                                company.getId(), request.getStart(), request.getEnd());

                writeElement(writer, "NumberOfEntries",
                                invoiceRepository.countWorkinDocsByCompanyIdAndPeriod(
                                                company.getId(), request.getStart(), request.getEnd()).toString());
                writeElement(writer, "TotalDebit", BigDecimal.ZERO.toString());
                writeElement(writer, "TotalCredit", totals.getTotalCredit().toString());

                for (Invoice invoice : workingDocs) {

                        String invoiceNo = invoice.getInvoiceNumber();

                        writer.writeStartElement("WorkDocument");
                        writeElement(writer, "DocumentNumber", invoiceNo);

                        writer.writeStartElement("DocumentStatus");
                        writeElement(writer, "WorkStatus",
                                        invoice.getInvoiceStatus().equals(InvoiceStatus.ANULLED) ? "A" : "N");
                        writeElement(writer, "WorkStatusDate", invoice.getInvoiceDate().toString());
                        writeElement(writer, "SourceID", null); // Perguntar ao Heitor Sobre Essa Linha
                        writeElement(writer, "SourceBilling", "P");
                        writer.writeEndElement(); // DocumentStatus

                        writeElement(writer, "Hash", invoice.getHashMsg());
                        writeElement(writer, "HashControl", "1");
                        writeElement(writer, "Period", invoice.getInvoiceDate().getMonthValue() + "");
                        writeElement(writer, "WorkDate",
                                        invoice.getInvoiceDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                        writeElement(writer, "WorkType", getInvoiceNumber(invoice.getInvoiceType()));

                        writeElement(writer, "SourceID", null); // Perguntar ao Heitor Sobre Essa Linha
                        writeElement(writer, "SystemEntryDate",
                                        invoice.getInvoiceDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                        writeElement(writer, "CustomerID", invoice.getCustomer().getId().toString());

                        Integer index = 1;

                        for (InvoiceLine line : invoice.getInvoiceLines()) {

                                writer.writeStartElement("Line");
                                writeElement(writer, "LineNumber", index.toString());

                                writeElement(writer, "ProductCode", line.getArticle().getId().toString());
                                writeElement(writer, "ProductDescription", limitar(line.getArticle().getDescription()));
                                writeElement(writer, "Quantity", line.getQuantity().toString());
                                writeElement(writer, "UnitOfMeasure", "UN");
                                writeElement(writer, "UnitPrice", line.getArticle().getPrice().toString());
                                writeElement(writer, "TaxPointDate",
                                                invoice.getInvoiceDate()
                                                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

                                writeElement(writer, "Description", limitar(line.getArticle().getDescription()));
                                writeElement(writer, "CreditAmount",
                                                line.getArticle().getPrice()
                                                                .multiply(BigDecimal.valueOf(line.getQuantity()))
                                                                .toString());

                                if (line.getIvaIncluded()) {
                                        writer.writeStartElement("Tax");
                                        writeElement(writer, "TaxType", "IVA");
                                        writeElement(writer, "TaxCountryRegion", "AO");
                                        writeElement(writer, "TaxCode", "NOR");
                                        writeElement(writer, "TaxPercentage", line.getIva_percentage().toString());
                                        writer.writeEndElement(); // Tax
                                        writeElement(writer, "SettlementAmount", "0");
                                } else {
                                        writer.writeStartElement("Tax");
                                        writeElement(writer, "TaxType", "IVA");
                                        writeElement(writer, "TaxCountryRegion", "AO");
                                        writeElement(writer, "TaxCode", "ISE");
                                        writeElement(writer, "TaxPercentage", "0.0000");
                                        writer.writeEndElement(); // Tax
                                        writeElement(writer, "TaxExemptionReason", line.getMotive_exclusion());
                                        writeElement(writer, "TaxExemptionCode",
                                                        line.getArticle().getTypeOfTax().getCodigo());
                                        writeElement(writer, "SettlementAmount", "0.0000");
                                }

                                writer.writeEndElement(); // Line
                                index++;
                        }

                        BigDecimal total = invoice.getTotal().subtract(
                                        invoice.getDiscountPercentage() != null ? invoice.getDiscountAmount()
                                                        : BigDecimal.ZERO);

                        writer.writeStartElement("DocumentTotals");
                        writeElement(writer, "TaxPayable", invoice.getTaxAmount().toString());
                        writeElement(writer, "NetTotal", total.toString());
                        writeElement(writer, "GrossTotal", total.add(invoice.getTaxAmount()).toString());
                        writer.writeEndElement(); // DocumentTotals

                        writer.writeEndElement(); // WorkDocument
                }

                writer.writeEndElement(); // WorkingDocuments

                // Payments
                writer.writeStartElement("Payments");

                List<Invoice> paymentsList = invoiceRepository.findAllPaymentsByCompanyIdAndPeriod(
                                company.getId(), request.getStart(), request.getEnd());
                PaymentsTotals paymentsTotals = invoiceRepository
                                .getPaymentsTotalCreditByCompanyIdAndPeriod(
                                                company.getId(), request.getStart(), request.getEnd());

                writeElement(writer, "NumberOfEntries",
                                invoiceRepository.countPaymentsByCompanyIdAndPeriod(
                                                company.getId(), request.getStart(), request.getEnd()).toString());
                writeElement(writer, "TotalDebit", BigDecimal.ZERO.toString());
                writeElement(writer, "TotalCredit", paymentsTotals.getTotalCredit().toString());

                for (Invoice recibo : paymentsList) {
                        writer.writeStartElement("Payment");
                        writeElement(writer, "PaymentRefNo", recibo.getInvoiceNumber());
                        writeElement(writer, "Period", recibo.getInvoiceDate().getMonthValue() + "");
                        writeElement(writer, "TransactionDate",
                                        recibo.getPaymentDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                        writeElement(writer, "PaymentType", "RC");
                        writeElement(writer, "SystemID", null); // Perguntar ao Heitor sobre essa linha

                        writer.writeStartElement("DocumentStatus");
                        writeElement(writer, "PaymentStatus", "N");
                        writeElement(writer, "PaymentStatusDate", recibo.getPaymentDate().toString());
                        writeElement(writer, "SourceID", null); // Perguntar ao Heitor sobre essa linha
                        writeElement(writer, "SourcePayment", "P");
                        writer.writeEndElement(); // DocumentStatus

                        writer.writeStartElement("PaymentMethod");
                        writeElement(writer, "PaymentAmount", recibo.getTotalAmount().toString());
                        writeElement(writer, "PaymentDate",
                                        recibo.getPaymentDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                        writer.writeEndElement(); // PaymentMethod

                        writeElement(writer, "SourceID", null); // Perguntar ao Heitor sobre essa linha
                        writeElement(writer, "SystemEntryDate", recibo.getInvoiceDate().toString());
                        writeElement(writer, "CustomerID", recibo.getCustomer().getId().toString());

                        writer.writeStartElement("Line");
                        writeElement(writer, "LineNumber", "1");

                        writer.writeStartElement("SourceDocumentID");
                        writeElement(writer, "OriginatingON", recibo.getInvoiceParent().getInvoiceNumber());
                        writeElement(writer, "InvoiceDate",
                                        recibo.getInvoiceParent().getInvoiceDate()
                                                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                        writer.writeEndElement(); // SourceDocumentID

                        writeElement(writer, "SettlementAmount", "0");
                        writeElement(writer, "CreditAmount", recibo.getInvoiceParent().getTotalAmount().toString());
                        writer.writeEndElement(); // Line

                        BigDecimal total = recibo.getTotal().subtract(
                                        recibo.getDiscountPercentage() != null ? recibo.getDiscountAmount()
                                                        : BigDecimal.ZERO);

                        writer.writeStartElement("DocumentTotals");
                        writeElement(writer, "TaxPayable", recibo.getTaxAmount().toString());
                        writeElement(writer, "NetTotal", total.toString());
                        writeElement(writer, "GrossTotal", total.add(recibo.getTaxAmount()).toString());

                        writer.writeEndElement(); // DocumentTotals

                        writer.writeEndElement(); // Payment
                }

                writer.writeEndElement(); // Payments
                writer.writeEndElement(); // SourceDocuments

                writer.writeEndElement(); // AuditFile
                writer.writeEndDocument();

                writer.flush();
                writer.close();

                // Obter o XML como array de bytes
                byte[] xmlBytes = byteArrayOutputStream.toByteArray();

                b2Service.createDirectory("libera/empresas/emp"
                                + (company.getId() < 10 ? "0" + company.getId() : company.getId())
                                + "/saft/");

                String fileKey = "libera/empresas/emp"
                                + (company.getId() < 10 ? "0" + company.getId() : company.getId())
                                + "/saft/" + fileName;

                b2Service.uploadFile(fileKey, xmlBytes, "application/xml");

                // Retornar o caminho do arquivo no bucket
                return fileKey;

        }

        // Método auxiliar para escrever elementos XML simples
        private void writeElement(XMLStreamWriter writer, String elementName, String elementValue)
                        throws XMLStreamException {
                writer.writeStartElement(elementName);
                writer.writeCharacters(elementValue != null ? elementValue : "");
                writer.writeEndElement();
        }

        public String limitar(String texto) {

                final int LIMITE_CARACTERES = 190;
                if (texto == null) {
                        return "";
                }
                if (texto.length() <= LIMITE_CARACTERES) {
                        return texto;
                } else {
                        return texto.substring(0, LIMITE_CARACTERES) + "...";
                }
        }

        private String getInvoiceNumber(InvoiceType type) {
                if (type.equals(InvoiceType.PROFORMA)) {
                        return "PP";
                } else if (type.equals(InvoiceType.FATURA)) {
                        return "FT";
                } else if (type.equals(InvoiceType.FATURA_RECIBO)) {
                        return "FR";
                } else if (type.equals(InvoiceType.RECIBO)) {
                        return "RC";
                } else {
                        return "NC";
                }
        }

}
