package com.sbconstructions.controller;

import com.sbconstructions.dto.ApiDtos.*;
import com.sbconstructions.service.*;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminPortalController {

    private final OrganizationService orgService;
    private final ProjectWorkflowService projectService;
    private final FinanceService financeService;
    private final PublicCmsService cmsService;

    public AdminPortalController(OrganizationService orgService, ProjectWorkflowService projectService,
                                 FinanceService financeService, PublicCmsService cmsService) {
        this.orgService = orgService;
        this.projectService = projectService;
        this.financeService = financeService;
        this.cmsService = cmsService;
    }

    // ===== ANALYTICS DASHBOARD =====
    @GetMapping("/dashboard")
    public AdminDashboardDto dashboard() {
        return financeService.getAdminDashboard();
    }

    // ===== EMPLOYEES (ADMIN ONLY) =====
    @GetMapping("/employees")
    public List<EmployeeDto> listEmployees(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String designation
    ) {
        return orgService.listEmployees(search, designation);
    }

    @PostMapping("/employees")
    public ResponseEntity<EmployeeDto> createEmployee(@Valid @RequestBody EmployeeUpsertRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orgService.createEmployee(req, auth.getName()));
    }

    @PutMapping("/employees/{id}")
    public EmployeeDto updateEmployee(@PathVariable UUID id, @Valid @RequestBody EmployeeUpsertRequest req, Authentication auth) {
        return orgService.updateEmployee(id, req, auth.getName());
    }

    @DeleteMapping("/employees/{id}")
    public ResponseEntity<Void> deactivateEmployee(@PathVariable UUID id, Authentication auth) {
        orgService.deactivateEmployee(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    // ===== CUSTOMERS =====
    @GetMapping("/customers")
    public List<CustomerDto> listCustomers(@RequestParam(required = false) String search) {
        return orgService.listCustomers(search);
    }

    @PostMapping("/customers")
    public ResponseEntity<CustomerDto> createCustomer(@Valid @RequestBody CustomerUpsertRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orgService.createCustomer(req, auth.getName()));
    }

    @PutMapping("/customers/{id}")
    public CustomerDto updateCustomer(@PathVariable UUID id, @Valid @RequestBody CustomerUpsertRequest req, Authentication auth) {
        return orgService.updateCustomer(id, req, auth.getName());
    }

    // ===== ENQUIRIES =====
    @GetMapping("/enquiries")
    public List<EnquiryDto> listEnquiries() {
        return orgService.listAllEnquiries();
    }

    @PutMapping("/enquiries/{id}")
    public EnquiryDto updateEnquiry(@PathVariable UUID id, @RequestBody EnquiryUpdateRequest req, Authentication auth) {
        return orgService.updateEnquiry(id, req, auth.getName());
    }

    @PostMapping("/enquiries/{id}/convert")
    public ResponseEntity<ProjectDto> convertEnquiry(@PathVariable UUID id, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orgService.convertEnquiryToProject(id, auth.getName()));
    }

    // ===== PROJECTS & 22-STAGE LIFECYCLE =====
    @GetMapping("/projects")
    public List<ProjectDto> listProjects() {
        return projectService.listAllProjectsAdmin();
    }

    @GetMapping("/projects/{id}")
    public ProjectDto getProject(@PathVariable UUID id) {
        return projectService.getProjectAdmin(id);
    }

    @PostMapping("/projects")
    public ResponseEntity<ProjectDto> createProject(@Valid @RequestBody ProjectUpsertRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(req, auth.getName()));
    }

    @PutMapping("/projects/{id}")
    public ProjectDto updateProject(@PathVariable UUID id, @Valid @RequestBody ProjectUpsertRequest req, Authentication auth) {
        return projectService.updateProject(id, req, auth.getName());
    }

    @PostMapping("/projects/{id}/assign")
    public ProjectDto assignEmployee(@PathVariable UUID id, @Valid @RequestBody AssignEmployeeRequest req, Authentication auth) {
        return projectService.assignEmployee(id, req, auth.getName());
    }

    @PutMapping("/milestones/{milestoneId}")
    public MilestoneDto updateMilestone(@PathVariable UUID milestoneId, @Valid @RequestBody MilestoneUpdateRequest req, Authentication auth) {
        return projectService.updateMilestone(milestoneId, req, auth.getName());
    }

    @PostMapping("/projects/{id}/updates")
    public ResponseEntity<ProjectUpdateDto> addUpdate(@PathVariable UUID id, @Valid @RequestBody ProjectUpdateCreateRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.addProjectUpdate(id, req, auth.getName()));
    }

    // ===== ARCHITECTURAL DESIGNS & DOCUMENTS =====
    @GetMapping("/designs")
    public List<ArchitecturalDesignDto> listDesigns() {
        return projectService.listAllDesignsAdmin();
    }

    @PostMapping(value = "/projects/{projectId}/designs", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ArchitecturalDesignDto> uploadDesign(
            @PathVariable UUID projectId,
            @RequestParam String title,
            @RequestParam String designType,
            @RequestParam(defaultValue = "1") Integer versionNumber,
            @RequestParam(defaultValue = "false") boolean sharedWithCustomer,
            @RequestParam("file") MultipartFile file,
            Authentication auth
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                projectService.uploadDesign(projectId, title, designType, versionNumber, sharedWithCustomer, file, auth.getName())
        );
    }

    @PutMapping("/designs/{designId}/status")
    public ArchitecturalDesignDto updateDesignStatus(@PathVariable UUID designId, @Valid @RequestBody DesignStatusUpdateRequest req, Authentication auth) {
        return projectService.updateDesignStatus(designId, req, auth.getName());
    }

    @GetMapping("/designs/{designId}/download")
    public ResponseEntity<Resource> downloadDesign(@PathVariable UUID designId) {
        var dl = projectService.downloadDesignAdmin(designId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(dl.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + dl.fileName() + "\"")
                .body(dl.resource());
    }

    @PostMapping(value = "/projects/{projectId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProjectDocumentDto> uploadDocument(
            @PathVariable UUID projectId,
            @RequestParam String title,
            @RequestParam String category,
            @RequestParam(defaultValue = "false") boolean sharedWithCustomer,
            @RequestParam("file") MultipartFile file,
            Authentication auth
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                projectService.uploadDocument(projectId, title, category, sharedWithCustomer, file, auth.getName())
        );
    }

    // ===== QUOTATIONS =====
    @GetMapping("/quotations")
    public List<QuotationDto> listQuotations() {
        return financeService.listAllQuotationsAdmin();
    }

    @PostMapping("/quotations")
    public ResponseEntity<QuotationDto> createQuotation(@Valid @RequestBody QuotationCreateRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(financeService.createQuotation(req, auth.getName()));
    }

    @GetMapping("/quotations/{id}/pdf")
    public ResponseEntity<byte[]> quotationPdf(@PathVariable UUID id) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=quotation-" + id + ".pdf")
                .body(financeService.generateQuotationPdfAdmin(id));
    }

    // ===== FINANCIALS (INVOICES, PAYMENTS, EXPENSES) =====
    @GetMapping("/invoices")
    public List<InvoiceDto> listInvoices() {
        return financeService.listAllInvoicesAdmin();
    }

    @PostMapping("/invoices")
    public ResponseEntity<InvoiceDto> createInvoice(@Valid @RequestBody InvoiceCreateRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(financeService.createInvoice(req, auth.getName()));
    }

    @GetMapping("/invoices/{id}/pdf")
    public ResponseEntity<byte[]> invoicePdf(@PathVariable UUID id) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice-" + id + ".pdf")
                .body(financeService.generateInvoicePdfAdmin(id));
    }

    @GetMapping("/payments")
    public List<PaymentDto> listPayments() {
        return financeService.listAllPaymentsAdmin();
    }

    @PostMapping("/payments")
    public ResponseEntity<PaymentDto> recordPayment(@Valid @RequestBody PaymentCreateRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(financeService.recordPayment(req, auth.getName()));
    }

    @GetMapping("/expenses")
    public List<ExpenseDto> listExpenses() {
        return financeService.listAllExpensesAdmin();
    }

    @PostMapping("/expenses")
    public ResponseEntity<ExpenseDto> recordExpense(@Valid @RequestBody ExpenseCreateRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(financeService.recordExpense(req, auth.getName()));
    }

    // ===== REPORTS (CSV EXPORT) =====
    @GetMapping("/reports/{type}/csv")
    public ResponseEntity<byte[]> exportCsv(@PathVariable String type) {
        String csv = financeService.exportCsvReport(type);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=sb-" + type + "-report.csv")
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    // ===== WEBSITE CMS =====
    @GetMapping("/cms/services")
    public List<ServiceDto> listServicesCms() { return cmsService.listAllServicesAdmin(); }

    @PostMapping("/cms/services")
    public ResponseEntity<ServiceDto> createService(@Valid @RequestBody ServiceUpsertRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cmsService.createService(req, auth.getName()));
    }

    @PutMapping("/cms/services/{id}")
    public ServiceDto updateService(@PathVariable UUID id, @Valid @RequestBody ServiceUpsertRequest req, Authentication auth) {
        return cmsService.updateService(id, req, auth.getName());
    }

    @GetMapping("/cms/portfolio")
    public List<PortfolioProjectDto> listPortfolioCms() { return cmsService.listAllPortfolioAdmin(); }

    @PostMapping("/cms/portfolio")
    public ResponseEntity<PortfolioProjectDto> createPortfolio(@Valid @RequestBody PortfolioUpsertRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cmsService.createPortfolio(req, auth.getName()));
    }

    @PutMapping("/cms/portfolio/{id}")
    public PortfolioProjectDto updatePortfolio(@PathVariable UUID id, @Valid @RequestBody PortfolioUpsertRequest req, Authentication auth) {
        return cmsService.updatePortfolio(id, req, auth.getName());
    }

    @DeleteMapping("/cms/portfolio/{id}")
    public ResponseEntity<Void> deletePortfolio(@PathVariable UUID id, Authentication auth) {
        cmsService.deletePortfolio(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cms/testimonials")
    public List<TestimonialDto> listTestimonialsCms() { return cmsService.listAllTestimonialsAdmin(); }

    @PostMapping("/cms/testimonials")
    public ResponseEntity<TestimonialDto> createTestimonial(@Valid @RequestBody TestimonialRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cmsService.createTestimonial(req, auth.getName()));
    }

    @DeleteMapping("/cms/testimonials/{id}")
    public ResponseEntity<Void> deleteTestimonial(@PathVariable UUID id, Authentication auth) {
        cmsService.deleteTestimonial(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/cms/settings")
    public Map<String, String> updateSettings(@RequestBody Map<String, String> updates, Authentication auth) {
        return cmsService.updateSettings(updates, auth.getName());
    }
}
