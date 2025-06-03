package com.libera.app.service.requests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.email.EmailService;
import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.exceptions.OperationNotPermittedException;
import com.libera.app.service.ServiceMapper;
import com.libera.app.service.ServiceRepository;
import com.libera.app.service.requests.comment.CommentMapper;
import com.libera.app.service.requests.comment.CommentRepository;
import com.libera.app.service.requests.comment.CommentRequest;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;
import com.libera.app.utils.FileUtils;
import com.resend.core.exception.ResendException;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ServiceRequestService {

        private final ServiceRequestRepository repository;
        private final ServiceRequestMapper mapper;
        private final ServiceRepository serviceRepository;
        private final ServiceMapper serviceMapper;
        private final CommentRepository commentRepository;
        private final CommentMapper commentMapper;
        private final EmailService emailService;

        @Value("${application.frontend.url}")
        private String servicesUrl;

        @Value("${application.data-storage}")
        private String storagePath;

        @Transactional
        public String createServiceRequest(ServiceRequestRequest request, User user) {
                var service = serviceRepository.findById(Base64Converter.base64ToNumber(request.getServiceId()))
                                .orElseThrow(() -> new EntityNotFoundException("Serviço não encontrado na plataforma"));

                var entity = mapper.toEntity(request, service, user.getCustomerCompany());

                return Base64Converter.numberToBase64(repository.save(entity).getId());
        }

        @Transactional
        public void uploadPaymentProve(MultipartFile file, String solicitacaoId, CustomerCompany company)
                        throws IOException {
                if (file != null && !file.isEmpty()) {
                        var serviceRequestToUpdated = repository.findById(Base64Converter.base64ToNumber(solicitacaoId))
                                        .orElseThrow(() -> new EntityNotFoundException(
                                                        "Pedido de serviço não encontrado"));

                        String fileName = file.getOriginalFilename();

                        Files.createDirectories(
                                        Paths.get(storagePath + "/empresas/emp"
                                                        + (company.getId() < 10 ? "0" + company.getId()
                                                                        : company.getId())
                                                        + "/servicos/pedidos"));

                        String fileKey = storagePath + "/empresas/emp"
                                        + (company.getId() < 10 ? "0" + company.getId() : company.getId())
                                        + "/servicos/pedidos/"
                                        + (serviceRequestToUpdated.getId() < 10 ? "0" + serviceRequestToUpdated.getId()
                                                        : serviceRequestToUpdated.getId())
                                        + fileName.replaceAll("/", "_");

                        Files.write(Paths.get(fileKey), file.getBytes());

                        serviceRequestToUpdated.setAttachmentFileKey(fileKey);
                        serviceRequestToUpdated.setFileName(fileName);

                        repository.save(serviceRequestToUpdated);
                } else {
                        throw new OperationNotPermittedException("Não foi selecionado nenhum comprovativo para upload");
                }
        }

        public List<ServiceRequestResponse> getServiceRequests() {
                return repository.findAll().stream()
                                .map(item -> mapper.toResponse(item, serviceMapper, commentMapper)).toList();
        }

        public List<ServiceRequestResponse> getServiceRequestsByStatus(ServiceRequestStatus status) {
                return repository.findByStatusOrderByDataCriacaoDesc(status).stream()
                                .map(item -> mapper.toResponse(item, serviceMapper, commentMapper)).toList();
        }

        public List<ServiceRequestResponse> getServiceRequestsByDateInterval(LocalDate start, LocalDate end) {
                return repository.findAllByDateInterval(start, end).stream()
                                .map(item -> mapper.toResponse(item, serviceMapper, commentMapper)).toList();
        }

        public List<ServiceRequestResponse> getServiceRequestsByStatusAndDateInterval(ServiceRequestStatus status,
                        LocalDate start,
                        LocalDate end) {
                return repository.findAllByStatusAndDateInterval(status, start, end).stream()
                                .map(item -> mapper.toResponse(item, serviceMapper, commentMapper)).toList();
        }

        public ServiceStatusResponse getStatus() {
                return ServiceStatusResponse.builder()
                                .totalCompleted(repository.countTotalCompleted())
                                .totalCancelled(repository.countTotalCancelled())
                                .totalInProgress(repository.countTotalInProgress())
                                .totalOverdue(repository.countTotalOverdue())
                                .totalRequested(repository.count())
                                .build();
        }

        public ServiceStatusResponse getStatusCompany(CustomerCompany company) {
                return ServiceStatusResponse.builder()
                                .totalCompleted(repository.countTotalCompletedByCompany(company.getId()))
                                .totalCancelled(repository.countTotalCancelledByCompany(company.getId()))
                                .totalInProgress(repository.countTotalInProgressByCompany(company.getId()))
                                .totalOverdue(repository.countTotalOverdueByCompany(company.getId()))
                                .totalRequested(repository.countTotalByCompany(company.getId()))
                                .build();
        }

        public List<ServiceRequestResponse> getServiceRequestsByCompany(CustomerCompany customerCompany) {
                return repository.findAllByCustomerCompanyIdOrderByDataCriacaoDesc(customerCompany.getId()).stream()
                                .map(item -> mapper.toResponse(item, serviceMapper, commentMapper)).toList();
        }

        public List<ServiceRequestResponse> getServiceRequestsCompanyByStatus(ServiceRequestStatus status,
                        CustomerCompany customerCompany) {
                return repository
                                .findAllByCustomerCompanyIdAndStatusOrderByDataCriacaoDesc(customerCompany.getId(),
                                                status)
                                .stream()
                                .map(item -> mapper.toResponse(item, serviceMapper, commentMapper)).toList();
        }

        public List<ServiceRequestResponse> getServiceRequestsCompanyByDateInterval(LocalDate start, LocalDate end,
                        CustomerCompany customerCompany) {
                return repository.findAllByCustomerCompanyAndDateInterval(customerCompany.getId(), start, end).stream()
                                .map(item -> mapper.toResponse(item, serviceMapper, commentMapper)).toList();
        }

        public List<ServiceRequestResponse> getServiceRequestsCompanyByStatusAndDateInterval(
                        ServiceRequestStatus status,
                        LocalDate start,
                        LocalDate end, CustomerCompany customerCompany) {
                return repository
                                .findAllByCustomerCompanyAndStatusAndDateInterval(customerCompany.getId(), start, end,
                                                status)
                                .stream()
                                .map(item -> mapper.toResponse(item, serviceMapper, commentMapper)).toList();
        }

        public ServiceRequestResponse getServiceRequest(String requestId) {
                return repository.findById(Base64Converter.base64ToNumber(requestId))
                                .map(item -> mapper.toResponse(item, serviceMapper, commentMapper))
                                .orElseThrow(() -> new EntityNotFoundException("Pedido de serviço não encontrado"));
        }

        public ServiceRequest getServiceRequestEntity(String requestId) {
                return repository.findById(Base64Converter.base64ToNumber(requestId))
                                .orElseThrow(() -> new EntityNotFoundException("Pedido de serviço não encontrado"));
        }

        public byte[] downloadPaymentProve(String fileKey) throws IOException {
                return FileUtils.readFileFromLocation(fileKey);
        }

        @Transactional
        public void updateRequestServiceStatus(String requestId, ServiceRequestStatus status) throws ResendException {
                var serviceRequest = repository.findById(Base64Converter.base64ToNumber(requestId))
                                .orElseThrow(() -> new EntityNotFoundException("Pedido de serviço não encontrado"));

                serviceRequest.setStatus(status);

                var adminUser = serviceRequest.getCustomerCompany().getUsers()
                                .stream()
                                .filter(user -> user.getRoles()
                                                .stream()
                                                .anyMatch(role -> role.getName().equals("ADMIN")))
                                .findFirst()
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Usuário administrador não encontrado"));

                if (status == ServiceRequestStatus.CANCELLED) {
                        emailService.sendEmail(Arrays.asList(adminUser.getEmail()), "Serviço Cancelado",
                                        "service-cancelled", Map.of(
                                                        "serviceName", serviceRequest.getService().getName(),
                                                        "fullname", adminUser.getFullname()));
                }
                if (status == ServiceRequestStatus.IN_PROGRESS) {
                        emailService.sendEmail(Arrays.asList(adminUser.getEmail()), "Serviço Confirmado",
                                        "service-confirmed", Map.of(
                                                        "serviceName", serviceRequest.getService().getName(),
                                                        "fullname", adminUser.getFullname(),
                                                        "serviceUrl", servicesUrl + "/cliente/servicos/solicitacoes/" +
                                                                        Base64Converter.numberToBase64(
                                                                                        serviceRequest.getId())));
                }

                repository.save(serviceRequest);
        }

        public List<ServiceRequestResponse> getServiceRequestsByCompanyId(String companyId) {
                return repository
                                .findAllByCustomerCompanyIdOrderByDataCriacaoDesc(
                                                Base64Converter.base64ToNumber(companyId))
                                .stream()
                                .map(item -> mapper.toResponse(item, serviceMapper, commentMapper)).toList();
        }

        public ServiceStatusResponse getStatusCompanyId(String companyId) {
                return ServiceStatusResponse.builder()
                                .totalCompleted(repository.countTotalCompletedByCompany(
                                                Base64Converter.base64ToNumber(companyId)))
                                .totalCancelled(repository.countTotalCancelledByCompany(
                                                Base64Converter.base64ToNumber(companyId)))
                                .totalInProgress(repository.countTotalInProgressByCompany(
                                                Base64Converter.base64ToNumber(companyId)))
                                .totalOverdue(repository
                                                .countTotalOverdueByCompany(Base64Converter.base64ToNumber(companyId)))
                                .totalRequested(repository
                                                .countTotalByCompany(Base64Converter.base64ToNumber(companyId)))
                                .build();
        }

        public List<ServiceRequestResponse> getServiceRequestsCompanyIdByStatus(ServiceRequestStatus status,
                        String companyId) {
                return repository
                                .findAllByCustomerCompanyIdAndStatusOrderByDataCriacaoDesc(
                                                Base64Converter.base64ToNumber(companyId),
                                                status)
                                .stream()
                                .map(item -> mapper.toResponse(item, serviceMapper, commentMapper)).toList();
        }

        public List<ServiceRequestResponse> getServiceRequestsCompanyIdByDateInterval(LocalDate start, LocalDate end,
                        String companyId) {
                return repository
                                .findAllByCustomerCompanyAndDateInterval(Base64Converter.base64ToNumber(companyId),
                                                start, end)
                                .stream()
                                .map(item -> mapper.toResponse(item, serviceMapper, commentMapper)).toList();
        }

        public List<ServiceRequestResponse> getServiceRequestsCompanyIdByStatusAndDateInterval(
                        ServiceRequestStatus status, LocalDate start,
                        LocalDate end, String companyId) {
                return repository
                                .findAllByCustomerCompanyAndStatusAndDateInterval(
                                                Base64Converter.base64ToNumber(companyId), start, end,
                                                status)
                                .stream()
                                .map(item -> mapper.toResponse(item, serviceMapper, commentMapper)).toList();
        }

        public String createRequestComment(CommentRequest request, String requestId) {
                var serviceRequest = repository.findById(Base64Converter.base64ToNumber(requestId))
                                .orElseThrow(() -> new EntityNotFoundException("Pedido de serviço não encontrado"));

                var comment = commentMapper.toEntity(request, serviceRequest);
                commentRepository.save(comment);

                serviceRequest.getCommentList().add(comment);

                repository.save(serviceRequest);
                return Base64Converter.numberToBase64(comment.getId());
        }

        public void uploadCommentDocument(String requestId, MultipartFile file, String commentId)
                        throws IOException {
                if (file != null && !file.isEmpty()) {
                        var serviceRequestToUpdated = repository.findById(Base64Converter.base64ToNumber(requestId))
                                        .orElseThrow(() -> new EntityNotFoundException(
                                                        "Pedido de serviço não encontrado"));

                        var comment = commentRepository.findById(Base64Converter.base64ToNumber(commentId))
                                        .orElseThrow(() -> new EntityNotFoundException(
                                                        "Comentário não encontrado"));

                        String fileName = file.getOriginalFilename();

                        Files.createDirectories(
                                        Paths.get(storagePath + "/empresas/emp"
                                                        + (serviceRequestToUpdated.getCustomerCompany().getId() < 10
                                                                        ? "0" + serviceRequestToUpdated
                                                                                        .getCustomerCompany()
                                                                                        .getId()
                                                                        : serviceRequestToUpdated.getCustomerCompany()
                                                                                        .getId())
                                                        + "/servicos/pedidos/comentarios"));

                        String fileKey = storagePath + "/empresas/emp"
                                        + (serviceRequestToUpdated.getCustomerCompany().getId() < 10
                                                        ? "0" + serviceRequestToUpdated.getCustomerCompany().getId()
                                                        : serviceRequestToUpdated.getCustomerCompany().getId())
                                        + "/servicos/pedidos/comentarios/"
                                        + (comment.getId() < 10 ? "0" + comment.getId()
                                                        : comment.getId())
                                        + fileName.replaceAll("/", "_");

                        Files.write(Paths.get(fileKey), file.getBytes());

                        comment.setDocumentKey(fileKey);
                        comment.setDocumentName(fileName);
                        comment.setHasDocumentAttached(true);

                        commentRepository.save(comment);
                } else {
                        throw new OperationNotPermittedException("Não foi selecionado nenhum documento para upload");
                }
        }

}
