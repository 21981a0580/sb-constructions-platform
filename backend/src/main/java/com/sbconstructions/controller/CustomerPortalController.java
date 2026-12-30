package com.sbconstructions.controller;

import com.sbconstructions.dto.ApiDtos.*;
import com.sbconstructions.entity.Customer;
import com.sbconstructions.repository.NotificationRepository;
import com.sbconstructions.service.*;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customer")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerPortalController {

    private final OrganizationService orgService;
    private final ProjectWorkflowService projectService;
    private final FinanceService financeService;
    private final NotificationRepository notificationRepo;

    public CustomerPortalController(OrganizationService orgService, ProjectWorkflowService projectService,
                                    FinanceService financeService, NotificationRepository notificationRepo) {
        this.orgService = orgService;
        this.projectService = projectService;
        this.financeService = financeService;
        this.notificationRepo = notificationRepo;
    }

    @GetMapping("/dashboard")
    public CustomerDashboardDto dashboard(Authentication auth) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        return financeService.getCustomerDashboard(c);
    }

    @GetMapping("/profile")
    public CustomerDto profile(Authentication auth) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        return new CustomerDto(c.getId(), c.getCustomerCode(), c.getFullName(), c.getEmail(), c.getPhone(),
                c.getAddress(), c.getCity(), c.getStatus(), null, c.getCreatedAt());
    }

    @PutMapping("/profile")
    public CustomerDto updateProfile(Authentication auth, @Valid @RequestBody CustomerProfileUpdateRequest req) {
        return orgService.updateOwnProfile(auth.getName(), req);
    }

    @GetMapping("/enquiries")
    public List<CustomerEnquiryDto> enquiries(Authentication auth) {
        return orgService.listCustomerEnquiries(auth.getName());
    }

    @PostMapping("/enquiries")
    public ResponseEntity<CustomerEnquiryDto> createEnquiry(Authentication auth, @Valid @RequestBody PublicEnquiryRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orgService.submitCustomerEnquiry(auth.getName(), req));
    }

    @GetMapping("/projects")
    public List<ProjectDto> projects(Authentication auth) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        return projectService.listProjectsForCustomer(c);
    }

    @GetMapping("/projects/{id}")
    public ProjectDto projectDetail(Authentication auth, @PathVariable UUID id) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        return projectService.getProjectForCustomer(id, c);
    }

    @GetMapping("/quotations")
    public List<QuotationDto> quotations(Authentication auth) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        return financeService.listQuotationsForCustomer(c);
    }

    @PostMapping("/quotations/{id}/decision")
    public QuotationDto decideQuotation(Authentication auth, @PathVariable UUID id, @Valid @RequestBody QuotationDecisionRequest req) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        return financeService.decideQuotation(id, c, req);
    }

    @GetMapping("/quotations/{id}/pdf")
    public ResponseEntity<byte[]> quotationPdf(Authentication auth, @PathVariable UUID id) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        byte[] pdf = financeService.generateQuotationPdfCustomer(id, c);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=quotation-" + id + ".pdf")
                .body(pdf);
    }

    @GetMapping("/invoices")
    public List<InvoiceDto> invoices(Authentication auth) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        return financeService.listInvoicesForCustomer(c);
    }

    @GetMapping("/invoices/{id}/pdf")
    public ResponseEntity<byte[]> invoicePdf(Authentication auth, @PathVariable UUID id) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        byte[] pdf = financeService.generateInvoicePdfCustomer(id, c);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice-" + id + ".pdf")
                .body(pdf);
    }

    @GetMapping("/payments")
    public List<PaymentDto> payments(Authentication auth) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        return financeService.listPaymentsForCustomer(c);
    }

    @GetMapping("/documents")
    public List<ProjectDocumentDto> documents(Authentication auth) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        return projectService.listDocumentsForCustomer(c);
    }

    @GetMapping("/documents/{id}/download")
    public ResponseEntity<Resource> downloadDocument(Authentication auth, @PathVariable UUID id) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        var dl = projectService.downloadDocumentForCustomer(id, c);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(dl.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + dl.fileName() + "\"")
                .body(dl.resource());
    }

    @GetMapping("/designs")
    public List<ArchitecturalDesignDto> designs(Authentication auth) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        return projectService.listDesignsForCustomer(c);
    }

    @GetMapping("/designs/{id}/download")
    public ResponseEntity<Resource> downloadDesign(Authentication auth, @PathVariable UUID id) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        var dl = projectService.downloadDesignForCustomer(id, c);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(dl.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + dl.fileName() + "\"")
                .body(dl.resource());
    }

    @GetMapping("/notifications")
    public List<NotificationDto> notifications(Authentication auth) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        if (c.getUser() == null) return List.of();
        return notificationRepo.findByUserIdOrderByCreatedAtDesc(c.getUser().getId()).stream()
                .map(n -> new NotificationDto(n.getId(), n.getTitle(), n.getMessage(), n.getCategory(), n.isRead(), n.getCreatedAt()))
                .toList();
    }

    @PatchMapping("/notifications/{id}/read")
    public ResponseEntity<Void> markRead(Authentication auth, @PathVariable UUID id) {
        Customer c = orgService.resolveCustomerForUser(auth.getName());
        notificationRepo.findById(id).ifPresent(n -> {
            if (c.getUser() != null && n.getUser().getId().equals(c.getUser().getId())) {
                n.setRead(true);
                notificationRepo.save(n);
            }
        });
        return ResponseEntity.noContent().build();
    }
}
