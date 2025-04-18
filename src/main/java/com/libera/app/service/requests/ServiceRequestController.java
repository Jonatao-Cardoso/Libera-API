package com.libera.app.service.requests;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.service.requests.comment.CommentRequest;
import com.libera.app.user.User;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/services/requests")
@Tag(name = "Service Request", description = "API para gerir pedidos de serviço")
@RequiredArgsConstructor
public class ServiceRequestController {

    private final ServiceRequestService service;

    @PostMapping
    public ResponseEntity<String> createServiceRequest(@RequestBody @Valid ServiceRequestRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createServiceRequest(request, user));
    }

    @PostMapping("/{requestId}/comment")
    public ResponseEntity<String> createRequestComment(@RequestBody @Valid CommentRequest request,
            @PathVariable("requestId") String requestId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createRequestComment(request, requestId));
    }

    @PostMapping("/{requestId}/comment/upload")
    @ResponseStatus(value = HttpStatus.OK)
    public void uploadCommentDocument(@RequestParam("documento") MultipartFile file,
            @RequestParam("commentId") String commentId, @PathVariable("requestId") String requestId)
            throws B2Exception, IOException {
        service.uploadCommentDocument(requestId, file, commentId);
    }

    @PostMapping("/upload")
    @ResponseStatus(value = HttpStatus.OK)
    public void uploadPaymentProve(@RequestParam("comprovativo") MultipartFile proveFile,
            @RequestParam("solicitacaoId") String solicitacaoId, @AuthenticationPrincipal User user)
            throws B2Exception, IOException {
        service.uploadPaymentProve(proveFile, solicitacaoId, user.getCustomerCompany());
    }

    @GetMapping
    public ResponseEntity<List<ServiceRequestResponse>> getServiceRequests() {
        return ResponseEntity.ok(service.getServiceRequests());
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<ServiceRequestResponse> getServiceRequest(@PathVariable("requestId") String requestId) {
        return ResponseEntity.ok(service.getServiceRequest(requestId));
    }

    @GetMapping("/download/payment-prove/{requestId}")
    public ResponseEntity<byte[]> downloadPaymentProve(@PathVariable("requestId") String requestId)
            throws IOException, B2Exception {
        var serviceRequest = service.getServiceRequestEntity(requestId);
        byte[] paymentProve = service.downloadPaymentProve(serviceRequest.getAttachmentFileKey());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=" + serviceRequest.getFileName())
                .body(paymentProve);

    }

    @PatchMapping("/update/status/{requestId}")
    @ResponseStatus(value = HttpStatus.ACCEPTED)
    public void updateRequestServiceStatus(@PathVariable("requestId") String requestId,
            @RequestParam("status") ServiceRequestStatus status) {
        service.updateRequestServiceStatus(requestId, status);
    }

    @GetMapping("/company")
    public ResponseEntity<List<ServiceRequestResponse>> getServiceRequestsByCompany(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getServiceRequestsByCompany(user.getCustomerCompany()));
    }

    @GetMapping("/count")
    public ResponseEntity<ServiceStatusResponse> getStatus() {
        return ResponseEntity.ok(service.getStatus());
    }

    @GetMapping("/company/count")
    public ResponseEntity<ServiceStatusResponse> getStatusCompany(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getStatusCompany(user.getCustomerCompany()));
    }

    @GetMapping("/status")
    public ResponseEntity<List<ServiceRequestResponse>> getServiceRequestsByStatus(
            @RequestParam("status") ServiceRequestStatus status) {
        return ResponseEntity.ok(service.getServiceRequestsByStatus(status));
    }

    @GetMapping("/date-interval")
    public ResponseEntity<List<ServiceRequestResponse>> getServiceRequestsByDateInterval(
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end) {
        return ResponseEntity.ok(service.getServiceRequestsByDateInterval(start, end));
    }

    @GetMapping("/status/date-interval")
    public ResponseEntity<List<ServiceRequestResponse>> getServiceRequestsByStatusAndDateInterval(
            @RequestParam("status") ServiceRequestStatus status,
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end) {
        return ResponseEntity.ok(service.getServiceRequestsByStatusAndDateInterval(status, start, end));
    }

    @GetMapping("/company/status")
    public ResponseEntity<List<ServiceRequestResponse>> getServiceRequestsCompanyByStatus(
            @RequestParam("status") ServiceRequestStatus status, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getServiceRequestsCompanyByStatus(status, user.getCustomerCompany()));
    }

    @GetMapping("/company/date-interval")
    public ResponseEntity<List<ServiceRequestResponse>> getServiceRequestsCompanyByDateInterval(
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @AuthenticationPrincipal User user) {
        return ResponseEntity
                .ok(service.getServiceRequestsCompanyByDateInterval(start, end, user.getCustomerCompany()));
    }

    @GetMapping("/company/status/date-interval")
    public ResponseEntity<List<ServiceRequestResponse>> getServiceRequestsCompanyByStatusAndDateInterval(
            @RequestParam("status") ServiceRequestStatus status,
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getServiceRequestsCompanyByStatusAndDateInterval(status, start, end,
                user.getCustomerCompany()));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<ServiceRequestResponse>> getServiceRequestsByCompanyId(
            @PathVariable("companyId") String companyId) {
        return ResponseEntity.ok(service.getServiceRequestsByCompanyId(companyId));
    }

    @GetMapping("/company/{companyId}/count")
    public ResponseEntity<ServiceStatusResponse> getStatusCompanyId(@PathVariable("companyId") String companyId) {
        return ResponseEntity.ok(service.getStatusCompanyId(companyId));
    }

    @GetMapping("/company/{companyId}/status")
    public ResponseEntity<List<ServiceRequestResponse>> getServiceRequestsCompanyIdByStatus(
            @RequestParam("status") ServiceRequestStatus status, @PathVariable("companyId") String companyId) {
        return ResponseEntity.ok(service.getServiceRequestsCompanyIdByStatus(status, companyId));
    }

    @GetMapping("/company/{companyId}/date-interval")
    public ResponseEntity<List<ServiceRequestResponse>> getServiceRequestsCompanyIdByDateInterval(
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @PathVariable("companyId") String companyId) {
        return ResponseEntity
                .ok(service.getServiceRequestsCompanyIdByDateInterval(start, end, companyId));
    }

    @GetMapping("/company/{companyId}/status/date-interval")
    public ResponseEntity<List<ServiceRequestResponse>> getServiceRequestsCompanyIdByStatusAndDateInterval(
            @RequestParam("status") ServiceRequestStatus status,
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @PathVariable("companyId") String companyId) {
        return ResponseEntity.ok(service.getServiceRequestsCompanyIdByStatusAndDateInterval(status, start, end,
                companyId));
    }

}
