package com.sbconstructions.service;

import com.sbconstructions.dto.ApiDtos.*;
import com.sbconstructions.entity.*;
import com.sbconstructions.exception.ApiException;
import com.sbconstructions.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;

@Service
public class FinanceService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final QuotationRepository quotationRepo;
    private final InvoiceRepository invoiceRepo;
    private final PaymentRepository paymentRepo;
    private final ExpenseRepository expenseRepo;
    private final CustomerRepository customerRepo;
    private final ProjectRepository projectRepo;
    private final EmployeeRepository employeeRepo;
    private final EnquiryRepository enquiryRepo;
    private final ActivityLogRepository activityLogRepo;
    private final NotificationRepository notificationRepo;
    private final PdfExportService pdfExportService;
    private final AuditNotificationService auditService;

    public FinanceService(QuotationRepository quotationRepo, InvoiceRepository invoiceRepo,
                          PaymentRepository paymentRepo, ExpenseRepository expenseRepo,
                          CustomerRepository customerRepo, ProjectRepository projectRepo,
                          EmployeeRepository employeeRepo, EnquiryRepository enquiryRepo,
                          ActivityLogRepository activityLogRepo, NotificationRepository notificationRepo,
                          PdfExportService pdfExportService, AuditNotificationService auditService) {
        this.quotationRepo = quotationRepo;
        this.invoiceRepo = invoiceRepo;
        this.paymentRepo = paymentRepo;
        this.expenseRepo = expenseRepo;
        this.customerRepo = customerRepo;
        this.projectRepo = projectRepo;
        this.employeeRepo = employeeRepo;
        this.enquiryRepo = enquiryRepo;
        this.activityLogRepo = activityLogRepo;
        this.notificationRepo = notificationRepo;
        this.pdfExportService = pdfExportService;
        this.auditService = auditService;
    }

    // ===== QUOTATIONS =====
    public List<QuotationDto> listAllQuotationsAdmin() {
        return quotationRepo.findAllByOrderByCreatedAtDesc().stream().map(this::toQuotationDto).toList();
    }

    public List<QuotationDto> listQuotationsForCustomer(Customer c) {
        return quotationRepo.findByCustomerIdAndSharedWithCustomerTrueOrderByCreatedAtDesc(c.getId())
                .stream().map(this::toQuotationDto).toList();
    }

    @Transactional
    public QuotationDto createQuotation(QuotationCreateRequest req, String actor) {
        Customer customer = customerRepo.findByIdAndDeletedFalse(req.customerId())
                .orElseThrow(() -> ApiException.notFound("Customer not found"));
        Project project = req.projectId() != null
                ? projectRepo.findByIdAndDeletedFalse(req.projectId()).orElseThrow(() -> ApiException.notFound("Project not found"))
                : null;

        Quotation q = new Quotation();
        q.setQuotationNumber("QTN-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        q.setCustomer(customer);
        q.setProject(project);
        q.setTitle(req.title().trim());
        q.setValidUntil(req.validUntil() != null ? req.validUntil() : LocalDate.now().plusDays(30));
        q.setNotes(req.notes());
        q.setSharedWithCustomer(req.sharedWithCustomer() == null || req.sharedWithCustomer());
        q.setStatus(q.isSharedWithCustomer() ? "SENT" : "DRAFT");

        BigDecimal subtotal = BigDecimal.ZERO;
        for (QuotationItemInput itemInput : req.items()) {
            BigDecimal lineTotal = itemInput.quantity().multiply(itemInput.unitPrice()).setScale(2, RoundingMode.HALF_UP);
            QuotationItem qi = new QuotationItem();
            qi.setQuotation(q);
            qi.setItemType(itemInput.itemType().trim().toUpperCase());
            qi.setDescription(itemInput.description().trim());
            qi.setUnit(itemInput.unit().trim());
            qi.setQuantity(itemInput.quantity().setScale(2, RoundingMode.HALF_UP));
            qi.setUnitPrice(itemInput.unitPrice().setScale(2, RoundingMode.HALF_UP));
            qi.setLineTotal(lineTotal);
            q.getItems().add(qi);
            subtotal = subtotal.add(lineTotal);
        }

        BigDecimal discount = req.discountAmount() != null ? req.discountAmount().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        if (discount.compareTo(subtotal) > 0) {
            throw ApiException.badRequest("Discount cannot exceed quotation subtotal");
        }
        BigDecimal taxable = subtotal.subtract(discount);
        BigDecimal gstPct = req.gstPercent() != null ? req.gstPercent().setScale(2, RoundingMode.HALF_UP) : new BigDecimal("18.00");
        BigDecimal gstAmt = taxable.multiply(gstPct).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal grandTotal = taxable.add(gstAmt).setScale(2, RoundingMode.HALF_UP);

        q.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        q.setDiscountAmount(discount);
        q.setGstPercent(gstPct);
        q.setGstAmount(gstAmt);
        q.setTotalAmount(grandTotal);

        q = quotationRepo.save(q);
        auditService.logActivity(actor, "CREATE_QUOTATION", "Quotation", q.getId().toString(), q.getQuotationNumber() + " INR " + q.getTotalAmount());
        if (q.isSharedWithCustomer()) {
            auditService.notifyUser(customer.getUser(), "New Quotation: " + q.getQuotationNumber(),
                    "Quotation '" + q.getTitle() + "' for INR " + q.getTotalAmount() + " has been shared for your review.", "QUOTATION");
        }
        return toQuotationDto(q);
    }

    @Transactional
    public QuotationDto decideQuotation(UUID id, Customer customer, QuotationDecisionRequest req) {
        Quotation q = quotationRepo.findByIdAndCustomerIdAndSharedWithCustomerTrue(id, customer.getId())
                .orElseThrow(() -> ApiException.notFound("Quotation not found"));
        String decision = req.decision().trim().toUpperCase();
        if (!decision.equals("APPROVED") && !decision.equals("REJECTED")) {
            throw ApiException.badRequest("Decision must be APPROVED or REJECTED");
        }
        q.setStatus(decision);
        q.setCustomerRemarks(req.remarks());
        q = quotationRepo.save(q);
        auditService.logActivity(customer.getEmail(), "QUOTATION_" + decision, "Quotation", q.getId().toString(), q.getQuotationNumber());
        return toQuotationDto(q);
    }

    public byte[] generateQuotationPdfAdmin(UUID id) {
        Quotation q = quotationRepo.findById(id).orElseThrow(() -> ApiException.notFound("Quotation not found"));
        return pdfExportService.generateQuotationPdf(q);
    }

    public byte[] generateQuotationPdfCustomer(UUID id, Customer customer) {
        Quotation q = quotationRepo.findByIdAndCustomerIdAndSharedWithCustomerTrue(id, customer.getId())
                .orElseThrow(() -> ApiException.notFound("Quotation not found"));
        return pdfExportService.generateQuotationPdf(q);
    }

    // ===== INVOICES & PAYMENTS =====
    public List<InvoiceDto> listAllInvoicesAdmin() {
        return invoiceRepo.findAllByOrderByCreatedAtDesc().stream().map(this::toInvoiceDto).toList();
    }

    public List<InvoiceDto> listInvoicesForCustomer(Customer c) {
        return invoiceRepo.findByCustomerIdOrderByCreatedAtDesc(c.getId()).stream().map(this::toInvoiceDto).toList();
    }

    @Transactional
    public InvoiceDto createInvoice(InvoiceCreateRequest req, String actor) {
        Customer customer = customerRepo.findByIdAndDeletedFalse(req.customerId())
                .orElseThrow(() -> ApiException.notFound("Customer not found"));
        Project project = req.projectId() != null
                ? projectRepo.findByIdAndDeletedFalse(req.projectId()).orElseThrow(() -> ApiException.notFound("Project not found"))
                : null;

        Invoice inv = new Invoice();
        inv.setInvoiceNumber("INV-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        inv.setCustomer(customer);
        inv.setProject(project);
        inv.setTitle(req.title().trim());
        inv.setDueDate(req.dueDate() != null ? req.dueDate() : LocalDate.now().plusDays(15));
        inv.setNotes(req.notes());
        inv.setStatus("ISSUED");

        BigDecimal subtotal = BigDecimal.ZERO;
        for (InvoiceItemInput itemIn : req.items()) {
            BigDecimal line = itemIn.quantity().multiply(itemIn.unitPrice()).setScale(2, RoundingMode.HALF_UP);
            InvoiceItem ii = new InvoiceItem();
            ii.setInvoice(inv);
            ii.setDescription(itemIn.description().trim());
            ii.setQuantity(itemIn.quantity().setScale(2, RoundingMode.HALF_UP));
            ii.setUnitPrice(itemIn.unitPrice().setScale(2, RoundingMode.HALF_UP));
            ii.setLineTotal(line);
            inv.getItems().add(ii);
            subtotal = subtotal.add(line);
        }

        BigDecimal gstPct = req.gstPercent() != null ? req.gstPercent().setScale(2, RoundingMode.HALF_UP) : new BigDecimal("18.00");
        BigDecimal gstAmt = subtotal.multiply(gstPct).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(gstAmt).setScale(2, RoundingMode.HALF_UP);

        inv.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        inv.setGstPercent(gstPct);
        inv.setGstAmount(gstAmt);
        inv.setTotalAmount(total);
        inv.setPaidAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));

        inv = invoiceRepo.save(inv);
        auditService.logActivity(actor, "CREATE_INVOICE", "Invoice", inv.getId().toString(), inv.getInvoiceNumber() + " INR " + inv.getTotalAmount());
        auditService.notifyUser(customer.getUser(), "Invoice Issued: " + inv.getInvoiceNumber(),
                "Invoice for '" + inv.getTitle() + "' (INR " + inv.getTotalAmount() + ") is due on " + inv.getDueDate(), "FINANCE");
        return toInvoiceDto(inv);
    }

    public byte[] generateInvoicePdfAdmin(UUID id) {
        Invoice inv = invoiceRepo.findById(id).orElseThrow(() -> ApiException.notFound("Invoice not found"));
        return pdfExportService.generateInvoicePdf(inv);
    }

    public byte[] generateInvoicePdfCustomer(UUID id, Customer c) {
        Invoice inv = invoiceRepo.findByIdAndCustomerId(id, c.getId())
                .orElseThrow(() -> ApiException.notFound("Invoice not found"));
        return pdfExportService.generateInvoicePdf(inv);
    }

    public List<PaymentDto> listAllPaymentsAdmin() {
        return paymentRepo.findAllByOrderByPaymentDateDesc().stream().map(this::toPaymentDto).toList();
    }

    public List<PaymentDto> listPaymentsForCustomer(Customer c) {
        return paymentRepo.findByCustomerIdOrderByPaymentDateDesc(c.getId()).stream().map(this::toPaymentDto).toList();
    }

    @Transactional
    public PaymentDto recordPayment(PaymentCreateRequest req, String actor) {
        Invoice inv = invoiceRepo.findById(req.invoiceId()).orElseThrow(() -> ApiException.notFound("Invoice not found"));
        BigDecimal remaining = inv.getTotalAmount().subtract(inv.getPaidAmount());
        BigDecimal payAmt = req.amount().setScale(2, RoundingMode.HALF_UP);
        if (payAmt.compareTo(remaining) > 0) {
            throw ApiException.badRequest("Payment exceeds invoice remaining balance of INR " + remaining);
        }

        Payment p = new Payment();
        p.setPaymentReference("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        p.setInvoice(inv);
        p.setCustomer(inv.getCustomer());
        p.setProject(inv.getProject());
        p.setAmount(payAmt);
        p.setPaymentMethod(req.paymentMethod().trim().toUpperCase());
        p.setPaymentDate(req.paymentDate() != null ? req.paymentDate() : LocalDate.now());
        p.setNotes(req.notes());
        p.setRecordedBy(actor);
        p = paymentRepo.save(p);

        BigDecimal newPaid = inv.getPaidAmount().add(payAmt).setScale(2, RoundingMode.HALF_UP);
        inv.setPaidAmount(newPaid);
        inv.setStatus(newPaid.compareTo(inv.getTotalAmount()) >= 0 ? "PAID" : "PARTIALLY_PAID");
        invoiceRepo.save(inv);

        auditService.logActivity(actor, "RECORD_PAYMENT", "Payment", p.getId().toString(), p.getPaymentReference() + " INR " + payAmt);
        auditService.notifyUser(inv.getCustomer().getUser(), "Payment Received",
                "Payment " + p.getPaymentReference() + " of INR " + payAmt + " received against " + inv.getInvoiceNumber(), "FINANCE");
        return toPaymentDto(p);
    }

    // ===== EXPENSES =====
    public List<ExpenseDto> listAllExpensesAdmin() {
        return expenseRepo.findAllByOrderByExpenseDateDesc().stream().map(this::toExpenseDto).toList();
    }

    @Transactional
    public ExpenseDto recordExpense(ExpenseCreateRequest req, String actor) {
        Project project = req.projectId() != null
                ? projectRepo.findByIdAndDeletedFalse(req.projectId()).orElseThrow(() -> ApiException.notFound("Project not found"))
                : null;
        Expense e = new Expense();
        e.setProject(project);
        e.setExpenseCategory(req.expenseCategory().trim().toUpperCase());
        e.setVendorName(req.vendorName());
        e.setDescription(req.description().trim());
        e.setAmount(req.amount().setScale(2, RoundingMode.HALF_UP));
        e.setExpenseDate(req.expenseDate() != null ? req.expenseDate() : LocalDate.now());
        e.setRecordedBy(actor);
        e = expenseRepo.save(e);
        auditService.logActivity(actor, "RECORD_EXPENSE", "Expense", e.getId().toString(), e.getExpenseCategory() + " INR " + e.getAmount());
        return toExpenseDto(e);
    }

    // ===== DASHBOARDS & CSV REPORTS =====
    public AdminDashboardDto getAdminDashboard() {
        List<Project> projects = projectRepo.findByDeletedFalseOrderByCreatedAtDesc();
        List<Invoice> invoices = invoiceRepo.findAll();
        List<Payment> payments = paymentRepo.findAll();
        List<Expense> expenses = expenseRepo.findAll();

        BigDecimal totalRevenue = payments.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalExpenses = expenses.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        BigDecimal outstanding = invoices.stream()
                .map(i -> i.getTotalAmount().subtract(i.getPaidAmount()))
                .filter(v -> v.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (Project p : projects) {
            byStatus.merge(p.getStatus(), 1L, Long::sum);
        }

        // Build 6-month finance chart series
        Map<String, BigDecimal> revByMonth = new LinkedHashMap<>();
        Map<String, BigDecimal> expByMonth = new LinkedHashMap<>();
        LocalDate now = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            LocalDate m = now.minusMonths(i);
            String label = m.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + m.getYear();
            revByMonth.put(label, BigDecimal.ZERO);
            expByMonth.put(label, BigDecimal.ZERO);
        }
        for (Payment p : payments) {
            String label = p.getPaymentDate().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + p.getPaymentDate().getYear();
            if (revByMonth.containsKey(label)) revByMonth.put(label, revByMonth.get(label).add(p.getAmount()));
        }
        for (Expense e : expenses) {
            String label = e.getExpenseDate().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + e.getExpenseDate().getYear();
            if (expByMonth.containsKey(label)) expByMonth.put(label, expByMonth.get(label).add(e.getAmount()));
        }
        List<MonthlyFinancePoint> series = revByMonth.keySet().stream()
                .map(k -> new MonthlyFinancePoint(k, revByMonth.get(k), expByMonth.get(k)))
                .toList();

        List<ActivityLogDto> logs = activityLogRepo.findTop30ByOrderByCreatedAtDesc().stream()
                .map(a -> new ActivityLogDto(a.getId(), a.getActorEmail(), a.getAction(), a.getEntityType(), a.getEntityId(), a.getDetails(), a.getCreatedAt()))
                .toList();

        return new AdminDashboardDto(
                customerRepo.countByDeletedFalse(),
                employeeRepo.countByDeletedFalse(),
                projects.size(),
                projectRepo.countByDeletedFalseAndStatusIgnoreCase("ACTIVE"),
                projectRepo.countByDeletedFalseAndStatusIgnoreCase("COMPLETED"),
                enquiryRepo.countByStatusIn(List.of("NEW", "IN_REVIEW", "FOLLOW_UP")),
                quotationRepo.countByStatusIn(List.of("DRAFT", "SENT")),
                totalRevenue,
                totalExpenses,
                outstanding,
                byStatus,
                series,
                logs
        );
    }

    public CustomerDashboardDto getCustomerDashboard(Customer customer) {
        long activeProjects = projectRepo.findByCustomerIdAndDeletedFalseOrderByCreatedAtDesc(customer.getId()).stream()
                .filter(p -> !"COMPLETED".equalsIgnoreCase(p.getStatus())).count();
        long pendingQuotes = quotationRepo.findByCustomerIdAndSharedWithCustomerTrueOrderByCreatedAtDesc(customer.getId()).stream()
                .filter(q -> "SENT".equalsIgnoreCase(q.getStatus())).count();
        List<Invoice> invs = invoiceRepo.findByCustomerIdOrderByCreatedAtDesc(customer.getId());
        BigDecimal totalInvoiced = invs.stream().map(Invoice::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalPaid = invs.stream().map(Invoice::getPaidAmount).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        BigDecimal outstanding = totalInvoiced.subtract(totalPaid).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        long unread = customer.getUser() != null
                ? notificationRepo.findByUserIdOrderByCreatedAtDesc(customer.getUser().getId()).stream().filter(n -> !n.isRead()).count()
                : 0;

        CustomerDto profile = new CustomerDto(customer.getId(), customer.getCustomerCode(), customer.getFullName(),
                customer.getEmail(), customer.getPhone(), customer.getAddress(), customer.getCity(),
                customer.getStatus(), null, customer.getCreatedAt());

        return new CustomerDashboardDto(profile, activeProjects, pendingQuotes, totalInvoiced, totalPaid, outstanding, unread);
    }

    public String exportCsvReport(String type) {
        StringBuilder sb = new StringBuilder();
        switch (type.toLowerCase(Locale.ROOT)) {
            case "customers" -> {
                sb.append("Code,Full Name,Email,Phone,City,Status\n");
                customerRepo.findByDeletedFalseOrderByCreatedAtDesc().forEach(c ->
                        sb.append(csv(c.getCustomerCode())).append(',').append(csv(c.getFullName())).append(',')
                                .append(csv(c.getEmail())).append(',').append(csv(c.getPhone())).append(',')
                                .append(csv(c.getCity())).append(',').append(csv(c.getStatus())).append('\n'));
            }
            case "employees" -> {
                sb.append("Code,Full Name,Designation,Department,Email,Joining Date,Salary,Status\n");
                employeeRepo.findByDeletedFalseOrderByCreatedAtDesc().forEach(e ->
                        sb.append(csv(e.getEmployeeCode())).append(',').append(csv(e.getFullName())).append(',')
                                .append(csv(e.getDesignation())).append(',').append(csv(e.getDepartment())).append(',')
                                .append(csv(e.getEmail())).append(',').append(e.getJoiningDate()).append(',')
                                .append(e.getSalary()).append(',').append(csv(e.getStatus())).append('\n'));
            }
            case "projects" -> {
                sb.append("Code,Title,Category,Customer,Location,Budget,Stage,Progress %,Status\n");
                projectRepo.findByDeletedFalseOrderByCreatedAtDesc().forEach(p ->
                        sb.append(csv(p.getProjectCode())).append(',').append(csv(p.getTitle())).append(',')
                                .append(csv(p.getCategory())).append(',').append(csv(p.getCustomer().getFullName())).append(',')
                                .append(csv(p.getLocation())).append(',').append(p.getBudget()).append(',')
                                .append(csv(p.getCurrentStage())).append(',').append(p.getProgressPercent()).append(',')
                                .append(csv(p.getStatus())).append('\n'));
            }
            case "revenue" -> {
                sb.append("Reference,Invoice,Customer,Amount,Method,Date\n");
                paymentRepo.findAllByOrderByPaymentDateDesc().forEach(p ->
                        sb.append(csv(p.getPaymentReference())).append(',').append(csv(p.getInvoice().getInvoiceNumber())).append(',')
                                .append(csv(p.getCustomer().getFullName())).append(',').append(p.getAmount()).append(',')
                                .append(csv(p.getPaymentMethod())).append(',').append(p.getPaymentDate()).append('\n'));
            }
            case "expenses" -> {
                sb.append("Date,Category,Project,Vendor,Description,Amount\n");
                expenseRepo.findAllByOrderByExpenseDateDesc().forEach(e ->
                        sb.append(e.getExpenseDate()).append(',').append(csv(e.getExpenseCategory())).append(',')
                                .append(csv(e.getProject() != null ? e.getProject().getTitle() : "General")).append(',')
                                .append(csv(e.getVendorName())).append(',').append(csv(e.getDescription())).append(',')
                                .append(e.getAmount()).append('\n'));
            }
            case "outstanding" -> {
                sb.append("Invoice #,Customer,Total,Paid,Outstanding,Status,Due Date\n");
                invoiceRepo.findAllByOrderByCreatedAtDesc().forEach(i -> {
                    BigDecimal bal = i.getTotalAmount().subtract(i.getPaidAmount());
                    if (bal.compareTo(BigDecimal.ZERO) > 0) {
                        sb.append(csv(i.getInvoiceNumber())).append(',').append(csv(i.getCustomer().getFullName())).append(',')
                                .append(i.getTotalAmount()).append(',').append(i.getPaidAmount()).append(',')
                                .append(bal).append(',').append(csv(i.getStatus())).append(',').append(i.getDueDate()).append('\n');
                    }
                });
            }
            default -> throw ApiException.badRequest("Unsupported report type: " + type);
        }
        return sb.toString();
    }

    private String csv(String v) {
        if (v == null) return "";
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }

    public QuotationDto toQuotationDto(Quotation q) {
        var items = q.getItems().stream()
                .map(i -> new QuotationItemDto(i.getId(), i.getItemType(), i.getDescription(), i.getUnit(), i.getQuantity(), i.getUnitPrice(), i.getLineTotal()))
                .toList();
        return new QuotationDto(q.getId(), q.getQuotationNumber(), q.getCustomer().getId(), q.getCustomer().getFullName(),
                q.getProject() != null ? q.getProject().getId() : null,
                q.getProject() != null ? q.getProject().getTitle() : null,
                q.getTitle(), q.getSubtotal(), q.getDiscountAmount(), q.getGstPercent(), q.getGstAmount(),
                q.getTotalAmount(), q.getStatus(), q.getValidUntil(), q.getNotes(), q.getCustomerRemarks(),
                q.isSharedWithCustomer(), q.getCreatedAt(), items);
    }

    public InvoiceDto toInvoiceDto(Invoice i) {
        var items = i.getItems().stream()
                .map(it -> new InvoiceItemDto(it.getId(), it.getDescription(), it.getQuantity(), it.getUnitPrice(), it.getLineTotal()))
                .toList();
        BigDecimal balance = i.getTotalAmount().subtract(i.getPaidAmount()).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        return new InvoiceDto(i.getId(), i.getInvoiceNumber(), i.getCustomer().getId(), i.getCustomer().getFullName(),
                i.getProject() != null ? i.getProject().getId() : null,
                i.getProject() != null ? i.getProject().getTitle() : null,
                i.getTitle(), i.getSubtotal(), i.getGstPercent(), i.getGstAmount(), i.getTotalAmount(),
                i.getPaidAmount(), balance, i.getStatus(), i.getDueDate(), i.getNotes(), i.getCreatedAt(), items);
    }

    public PaymentDto toPaymentDto(Payment p) {
        return new PaymentDto(p.getId(), p.getPaymentReference(), p.getInvoice().getId(), p.getInvoice().getInvoiceNumber(),
                p.getCustomer().getId(), p.getCustomer().getFullName(),
                p.getProject() != null ? p.getProject().getId() : null,
                p.getProject() != null ? p.getProject().getTitle() : null,
                p.getAmount(), p.getPaymentMethod(), p.getPaymentDate(), p.getNotes(), p.getRecordedBy());
    }

    public ExpenseDto toExpenseDto(Expense e) {
        return new ExpenseDto(e.getId(),
                e.getProject() != null ? e.getProject().getId() : null,
                e.getProject() != null ? e.getProject().getTitle() : "General Operations",
                e.getExpenseCategory(), e.getVendorName(), e.getDescription(), e.getAmount(), e.getExpenseDate(), e.getRecordedBy());
    }
}
