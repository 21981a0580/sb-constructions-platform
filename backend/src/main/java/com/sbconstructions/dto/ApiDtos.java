package com.sbconstructions.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ApiDtos {

    // ===== AUTH =====
    public record RegisterRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 25) String phone,
            @NotBlank @Size(min = 8, max = 72) String password,
            String address,
            String city
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record BootstrapAdminRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 10, max = 72) String password
    ) {}

    public record RefreshTokenRequest(@NotBlank String refreshToken) {}
    public record ForgotPasswordRequest(@NotBlank @Email String email) {}
    public record ResetPasswordRequest(@NotBlank String token, @NotBlank @Size(min = 8, max = 72) String newPassword) {}

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            UUID userId,
            String fullName,
            String email,
            List<String> roles
    ) {}

    public record BootstrapStatusResponse(boolean adminInitialized) {}

    // ===== PUBLIC & CMS =====
    public record ServiceDto(
            UUID id, String slug, String title, String category,
            String shortDescription, String fullDescription, String imageUrl,
            String startingPriceLabel, Integer displayOrder, boolean published
    ) {}

    public record ServiceUpsertRequest(
            @NotBlank String title,
            @NotBlank String category,
            @NotBlank String shortDescription,
            @NotBlank String fullDescription,
            String imageUrl,
            String startingPriceLabel,
            Integer displayOrder,
            Boolean published
    ) {}

    public record PortfolioImageDto(UUID id, String imageUrl, String caption, String imageType, Integer displayOrder) {}

    public record PortfolioProjectDto(
            UUID id, String slug, String title, String category, String location,
            String description, String highlights, String coverImageUrl,
            String beforeImageUrl, String afterImageUrl, String floorPlanUrl, String render3dUrl,
            String areaSqft, String projectStatus, LocalDate completionDate,
            boolean featured, boolean published, List<PortfolioImageDto> images
    ) {}

    public record PortfolioUpsertRequest(
            @NotBlank String title,
            @NotBlank String category,
            @NotBlank String location,
            @NotBlank String description,
            String highlights,
            @NotBlank String coverImageUrl,
            String beforeImageUrl,
            String afterImageUrl,
            String floorPlanUrl,
            String render3dUrl,
            String areaSqft,
            String projectStatus,
            LocalDate completionDate,
            Boolean featured,
            Boolean published
    ) {}

    public record PublicTeamMemberDto(String fullName, String designation, String department, String profileImageUrl) {}

    public record TestimonialDto(UUID id, String clientName, String projectTitle, String location, Integer rating, String quote, boolean published) {}
    public record TestimonialRequest(@NotBlank String clientName, String projectTitle, String location, @Min(1) @Max(5) Integer rating, @NotBlank String quote, Boolean published) {}

    // ===== ENQUIRIES =====
    public record PublicEnquiryRequest(
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank String phone,
            @NotBlank String serviceType,
            String projectLocation,
            String estimatedBudget,
            @NotBlank String message
    ) {}

    public record EnquiryDto(
            UUID id, String enquiryCode, UUID customerId, String fullName, String email, String phone,
            String serviceType, String projectLocation, String estimatedBudget, String message,
            String status, UUID assignedEmployeeId, String assignedEmployeeName,
            LocalDate followUpDate, String internalNotes, UUID convertedProjectId, LocalDateTime createdAt
    ) {}

    public record CustomerEnquiryDto(
            UUID id, String enquiryCode, String serviceType, String projectLocation,
            String estimatedBudget, String message, String status, LocalDateTime createdAt
    ) {}

    public record EnquiryUpdateRequest(String status, UUID assignedEmployeeId, LocalDate followUpDate, String internalNotes) {}

    // ===== EMPLOYEES (ADMIN ONLY) =====
    public record EmployeeDto(
            UUID id, String employeeCode, String fullName, String email, String phone,
            String address, String designation, String department, LocalDate joiningDate,
            BigDecimal salary, String profileImageUrl, String workHistory, String status,
            List<String> assignedProjects
    ) {}

    public record EmployeeUpsertRequest(
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank String phone,
            String address,
            @NotBlank String designation,
            @NotBlank String department,
            @NotNull LocalDate joiningDate,
            @NotNull @DecimalMin("0.01") BigDecimal salary,
            String profileImageUrl,
            String workHistory,
            String status
    ) {}

    // ===== CUSTOMERS =====
    public record CustomerDto(
            UUID id, String customerCode, String fullName, String email, String phone,
            String address, String city, String status, String notes, LocalDateTime createdAt
    ) {}

    public record CustomerUpsertRequest(
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank String phone,
            String address,
            String city,
            String status,
            String notes
    ) {}

    public record CustomerProfileUpdateRequest(
            @NotBlank String fullName,
            @NotBlank String phone,
            String address,
            String city
    ) {}

    // ===== PROJECTS & LIFECYCLE =====
    public record MilestoneDto(
            UUID id, Integer stageOrder, String stageName, String description,
            LocalDate dueDate, String status, Integer progressPercent
    ) {}

    public record MilestoneUpdateRequest(String status, @Min(0) @Max(100) Integer progressPercent, LocalDate dueDate, String description) {}

    public record ProjectUpdateDto(UUID id, String title, String content, String photoUrl, boolean customerVisible, String createdBy, LocalDateTime createdAt) {}
    public record ProjectUpdateCreateRequest(@NotBlank String title, @NotBlank String content, String photoUrl, Boolean customerVisible) {}

    public record ProjectAssignmentDto(UUID id, UUID employeeId, String employeeName, String designation, String roleOnProject) {}
    public record AssignEmployeeRequest(@NotNull UUID employeeId, @NotBlank String roleOnProject) {}

    public record ProjectDocumentDto(UUID id, UUID projectId, String projectTitle, String title, String category, String originalFileName, String contentType, Long fileSize, boolean sharedWithCustomer, String uploadedBy, LocalDateTime createdAt) {}

    public record ArchitecturalDesignDto(
            UUID id, UUID projectId, String projectTitle, String title, String designType,
            Integer versionNumber, String approvalStatus, String reviewComment,
            String originalFileName, String contentType, Long fileSize,
            boolean sharedWithCustomer, String uploadedBy, LocalDateTime createdAt
    ) {}

    public record DesignStatusUpdateRequest(@NotBlank String approvalStatus, String reviewComment, Boolean sharedWithCustomer) {}

    public record ProjectDto(
            UUID id, String projectCode, String title, String category,
            UUID customerId, String customerName, String location, String description,
            BigDecimal budget, LocalDate startDate, LocalDate targetEndDate,
            String currentStage, Integer progressPercent, String status, String internalNotes,
            List<ProjectAssignmentDto> team, List<MilestoneDto> milestones,
            List<ProjectUpdateDto> updates, List<ProjectDocumentDto> documents,
            List<ArchitecturalDesignDto> designs
    ) {}

    public record ProjectUpsertRequest(
            @NotBlank String title,
            @NotBlank String category,
            @NotNull UUID customerId,
            @NotBlank String location,
            String description,
            @NotNull @DecimalMin("0.01") BigDecimal budget,
            LocalDate startDate,
            LocalDate targetEndDate,
            String currentStage,
            @Min(0) @Max(100) Integer progressPercent,
            String status,
            String internalNotes,
            Boolean initialize22Stages
    ) {}

    // ===== QUOTATIONS =====
    public record QuotationItemInput(
            @NotBlank String itemType,
            @NotBlank String description,
            @NotBlank String unit,
            @NotNull @DecimalMin("0.01") BigDecimal quantity,
            @NotNull @DecimalMin("0.00") BigDecimal unitPrice
    ) {}

    public record QuotationItemDto(UUID id, String itemType, String description, String unit, BigDecimal quantity, BigDecimal unitPrice, BigDecimal lineTotal) {}

    public record QuotationCreateRequest(
            @NotNull UUID customerId,
            UUID projectId,
            @NotBlank String title,
            @DecimalMin("0.00") BigDecimal discountAmount,
            @DecimalMin("0.00") @DecimalMax("50.00") BigDecimal gstPercent,
            LocalDate validUntil,
            String notes,
            Boolean sharedWithCustomer,
            @NotEmpty @Valid List<QuotationItemInput> items
    ) {}

    public record QuotationDecisionRequest(@NotBlank String decision, String remarks) {}

    public record QuotationDto(
            UUID id, String quotationNumber, UUID customerId, String customerName,
            UUID projectId, String projectTitle, String title,
            BigDecimal subtotal, BigDecimal discountAmount, BigDecimal gstPercent,
            BigDecimal gstAmount, BigDecimal totalAmount, String status,
            LocalDate validUntil, String notes, String customerRemarks,
            boolean sharedWithCustomer, LocalDateTime createdAt, List<QuotationItemDto> items
    ) {}

    // ===== FINANCE (INVOICES, PAYMENTS, EXPENSES) =====
    public record InvoiceItemInput(@NotBlank String description, @NotNull @DecimalMin("0.01") BigDecimal quantity, @NotNull @DecimalMin("0.00") BigDecimal unitPrice) {}
    public record InvoiceItemDto(UUID id, String description, BigDecimal quantity, BigDecimal unitPrice, BigDecimal lineTotal) {}

    public record InvoiceCreateRequest(
            @NotNull UUID customerId,
            UUID projectId,
            @NotBlank String title,
            @DecimalMin("0.00") @DecimalMax("50.00") BigDecimal gstPercent,
            LocalDate dueDate,
            String notes,
            @NotEmpty @Valid List<InvoiceItemInput> items
    ) {}

    public record InvoiceDto(
            UUID id, String invoiceNumber, UUID customerId, String customerName,
            UUID projectId, String projectTitle, String title,
            BigDecimal subtotal, BigDecimal gstPercent, BigDecimal gstAmount,
            BigDecimal totalAmount, BigDecimal paidAmount, BigDecimal balanceAmount,
            String status, LocalDate dueDate, String notes, LocalDateTime createdAt,
            List<InvoiceItemDto> items
    ) {}

    public record PaymentCreateRequest(
            @NotNull UUID invoiceId,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotBlank String paymentMethod,
            LocalDate paymentDate,
            String notes
    ) {}

    public record PaymentDto(
            UUID id, String paymentReference, UUID invoiceId, String invoiceNumber,
            UUID customerId, String customerName, UUID projectId, String projectTitle,
            BigDecimal amount, String paymentMethod, LocalDate paymentDate, String notes, String recordedBy
    ) {}

    public record ExpenseCreateRequest(
            UUID projectId,
            @NotBlank String expenseCategory,
            String vendorName,
            @NotBlank String description,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            LocalDate expenseDate
    ) {}

    public record ExpenseDto(
            UUID id, UUID projectId, String projectTitle, String expenseCategory,
            String vendorName, String description, BigDecimal amount, LocalDate expenseDate, String recordedBy
    ) {}

    // ===== NOTIFICATIONS, AUDIT, ANALYTICS =====
    public record NotificationDto(UUID id, String title, String message, String category, boolean read, LocalDateTime createdAt) {}
    public record ActivityLogDto(UUID id, String actorEmail, String action, String entityType, String entityId, String details, LocalDateTime createdAt) {}

    public record MonthlyFinancePoint(String month, BigDecimal revenue, BigDecimal expenses) {}

    public record AdminDashboardDto(
            long totalCustomers,
            long totalEmployees,
            long totalProjects,
            long activeProjects,
            long completedProjects,
            long pendingEnquiries,
            long pendingQuotations,
            BigDecimal totalRevenue,
            BigDecimal totalExpenses,
            BigDecimal outstandingPayments,
            Map<String, Long> projectsByStatus,
            List<MonthlyFinancePoint> financeSeries,
            List<ActivityLogDto> recentActivities
    ) {}

    public record CustomerDashboardDto(
            CustomerDto profile,
            long activeProjects,
            long pendingQuotations,
            BigDecimal totalInvoiced,
            BigDecimal totalPaid,
            BigDecimal outstandingBalance,
            long unreadNotifications
    ) {}
}
