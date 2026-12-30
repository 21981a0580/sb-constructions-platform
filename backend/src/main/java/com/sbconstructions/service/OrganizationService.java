package com.sbconstructions.service;

import com.sbconstructions.dto.ApiDtos.*;
import com.sbconstructions.entity.*;
import com.sbconstructions.exception.ApiException;
import com.sbconstructions.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class OrganizationService {

    private final EmployeeRepository employeeRepo;
    private final CustomerRepository customerRepo;
    private final EnquiryRepository enquiryRepo;
    private final UserRepository userRepo;
    private final ProjectAssignmentRepository assignmentRepo;
    private final ProjectWorkflowService projectWorkflowService;
    private final AuditNotificationService auditService;

    public OrganizationService(EmployeeRepository employeeRepo, CustomerRepository customerRepo,
                               EnquiryRepository enquiryRepo, UserRepository userRepo,
                               ProjectAssignmentRepository assignmentRepo, ProjectWorkflowService projectWorkflowService,
                               AuditNotificationService auditService) {
        this.employeeRepo = employeeRepo;
        this.customerRepo = customerRepo;
        this.enquiryRepo = enquiryRepo;
        this.userRepo = userRepo;
        this.assignmentRepo = assignmentRepo;
        this.projectWorkflowService = projectWorkflowService;
        this.auditService = auditService;
    }

    // ===== EMPLOYEES (ADMIN ONLY) =====
    public List<EmployeeDto> listEmployees(String search, String designation) {
        return employeeRepo.findByDeletedFalseOrderByCreatedAtDesc().stream()
                .filter(e -> designation == null || designation.isBlank() || designation.equalsIgnoreCase("ALL")
                        || e.getDesignation().equalsIgnoreCase(designation))
                .filter(e -> search == null || search.isBlank()
                        || e.getFullName().toLowerCase().contains(search.toLowerCase())
                        || e.getEmployeeCode().toLowerCase().contains(search.toLowerCase())
                        || e.getEmail().toLowerCase().contains(search.toLowerCase()))
                .map(this::toEmployeeDto)
                .toList();
    }

    @Transactional
    public EmployeeDto createEmployee(EmployeeUpsertRequest req, String actor) {
        if (employeeRepo.existsByEmailIgnoreCaseAndDeletedFalse(req.email().trim())) {
            throw ApiException.conflict("Employee email already exists");
        }
        Employee e = new Employee();
        e.setEmployeeCode("SBE-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        applyEmployee(e, req);
        e = employeeRepo.save(e);
        auditService.logActivity(actor, "CREATE_EMPLOYEE", "Employee", e.getId().toString(), e.getFullName() + " (" + e.getDesignation() + ")");
        return toEmployeeDto(e);
    }

    @Transactional
    public EmployeeDto updateEmployee(UUID id, EmployeeUpsertRequest req, String actor) {
        Employee e = employeeRepo.findByIdAndDeletedFalse(id).orElseThrow(() -> ApiException.notFound("Employee not found"));
        applyEmployee(e, req);
        e = employeeRepo.save(e);
        auditService.logActivity(actor, "UPDATE_EMPLOYEE", "Employee", e.getId().toString(), e.getFullName());
        return toEmployeeDto(e);
    }

    @Transactional
    public void deactivateEmployee(UUID id, String actor) {
        Employee e = employeeRepo.findByIdAndDeletedFalse(id).orElseThrow(() -> ApiException.notFound("Employee not found"));
        e.setStatus("INACTIVE");
        e.setDeleted(true);
        employeeRepo.save(e);
        auditService.logActivity(actor, "DEACTIVATE_EMPLOYEE", "Employee", e.getId().toString(), e.getFullName());
    }

    // ===== CUSTOMERS =====
    public List<CustomerDto> listCustomers(String search) {
        return customerRepo.findByDeletedFalseOrderByCreatedAtDesc().stream()
                .filter(c -> search == null || search.isBlank()
                        || c.getFullName().toLowerCase().contains(search.toLowerCase())
                        || c.getEmail().toLowerCase().contains(search.toLowerCase())
                        || c.getCustomerCode().toLowerCase().contains(search.toLowerCase()))
                .map(this::toCustomerDto)
                .toList();
    }

    @Transactional
    public CustomerDto createCustomer(CustomerUpsertRequest req, String actor) {
        if (customerRepo.existsByEmailIgnoreCaseAndDeletedFalse(req.email().trim())) {
            throw ApiException.conflict("Customer email already exists");
        }
        Customer c = new Customer();
        c.setCustomerCode("SBC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        applyCustomer(c, req);
        c = customerRepo.save(c);
        auditService.logActivity(actor, "CREATE_CUSTOMER", "Customer", c.getId().toString(), c.getFullName());
        return toCustomerDto(c);
    }

    @Transactional
    public CustomerDto updateCustomer(UUID id, CustomerUpsertRequest req, String actor) {
        Customer c = customerRepo.findByIdAndDeletedFalse(id).orElseThrow(() -> ApiException.notFound("Customer not found"));
        applyCustomer(c, req);
        c = customerRepo.save(c);
        auditService.logActivity(actor, "UPDATE_CUSTOMER", "Customer", c.getId().toString(), c.getFullName());
        return toCustomerDto(c);
    }

    public Customer resolveCustomerForUser(String userEmail) {
        User u = userRepo.findByEmailIgnoreCaseAndDeletedFalse(userEmail)
                .orElseThrow(() -> ApiException.unauthorized("User account not found"));
        return customerRepo.findByUserIdAndDeletedFalse(u.getId())
                .or(() -> customerRepo.findByEmailIgnoreCaseAndDeletedFalse(userEmail))
                .orElseThrow(() -> ApiException.notFound("Customer profile not linked to this account"));
    }

    @Transactional
    public CustomerDto updateOwnProfile(String userEmail, CustomerProfileUpdateRequest req) {
        Customer c = resolveCustomerForUser(userEmail);
        c.setFullName(req.fullName().trim());
        c.setPhone(req.phone().trim());
        c.setAddress(req.address());
        c.setCity(req.city());
        if (c.getUser() != null) {
            c.getUser().setFullName(req.fullName().trim());
            c.getUser().setPhone(req.phone().trim());
            userRepo.save(c.getUser());
        }
        return toCustomerDto(customerRepo.save(c));
    }

    // ===== ENQUIRIES =====
    public List<EnquiryDto> listAllEnquiries() {
        return enquiryRepo.findAllByOrderByCreatedAtDesc().stream().map(this::toEnquiryDto).toList();
    }

    public List<CustomerEnquiryDto> listCustomerEnquiries(String userEmail) {
        Customer c = resolveCustomerForUser(userEmail);
        return enquiryRepo.findByCustomerIdOrderByCreatedAtDesc(c.getId()).stream()
                .map(e -> new CustomerEnquiryDto(e.getId(), e.getEnquiryCode(), e.getServiceType(),
                        e.getProjectLocation(), e.getEstimatedBudget(), e.getMessage(), e.getStatus(), e.getCreatedAt()))
                .toList();
    }

    @Transactional
    public CustomerEnquiryDto submitCustomerEnquiry(String userEmail, PublicEnquiryRequest req) {
        Customer c = resolveCustomerForUser(userEmail);
        Enquiry e = new Enquiry();
        e.setEnquiryCode("ENQ-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        e.setCustomer(c);
        e.setFullName(c.getFullName());
        e.setEmail(c.getEmail());
        e.setPhone(req.phone() != null && !req.phone().isBlank() ? req.phone().trim() : c.getPhone());
        e.setServiceType(req.serviceType().trim());
        e.setProjectLocation(req.projectLocation());
        e.setEstimatedBudget(req.estimatedBudget());
        e.setMessage(req.message().trim());
        e.setStatus("NEW");
        e = enquiryRepo.save(e);
        auditService.logActivity(userEmail, "CUSTOMER_ENQUIRY", "Enquiry", e.getId().toString(), e.getServiceType());
        return new CustomerEnquiryDto(e.getId(), e.getEnquiryCode(), e.getServiceType(),
                e.getProjectLocation(), e.getEstimatedBudget(), e.getMessage(), e.getStatus(), e.getCreatedAt());
    }

    @Transactional
    public EnquiryDto updateEnquiry(UUID id, EnquiryUpdateRequest req, String actor) {
        Enquiry e = enquiryRepo.findById(id).orElseThrow(() -> ApiException.notFound("Enquiry not found"));
        if (req.status() != null && !req.status().isBlank()) e.setStatus(req.status().trim().toUpperCase());
        if (req.assignedEmployeeId() != null) {
            Employee emp = employeeRepo.findByIdAndDeletedFalse(req.assignedEmployeeId())
                    .orElseThrow(() -> ApiException.notFound("Assigned employee not found"));
            e.setAssignedEmployee(emp);
        }
        if (req.followUpDate() != null) e.setFollowUpDate(req.followUpDate());
        if (req.internalNotes() != null) e.setInternalNotes(req.internalNotes());
        e = enquiryRepo.save(e);
        auditService.logActivity(actor, "UPDATE_ENQUIRY", "Enquiry", e.getId().toString(), "Status: " + e.getStatus());
        return toEnquiryDto(e);
    }

    @Transactional
    public ProjectDto convertEnquiryToProject(UUID enquiryId, String actor) {
        Enquiry e = enquiryRepo.findById(enquiryId).orElseThrow(() -> ApiException.notFound("Enquiry not found"));
        Customer customer = e.getCustomer();
        if (customer == null) {
            customer = customerRepo.findByEmailIgnoreCaseAndDeletedFalse(e.getEmail()).orElseGet(() -> {
                Customer nc = new Customer();
                nc.setCustomerCode("SBC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
                nc.setFullName(e.getFullName());
                nc.setEmail(e.getEmail());
                nc.setPhone(e.getPhone());
                nc.setAddress(e.getProjectLocation());
                nc.setStatus("ACTIVE");
                return customerRepo.save(nc);
            });
            e.setCustomer(customer);
        }

        ProjectUpsertRequest projReq = new ProjectUpsertRequest(
                e.getServiceType() + " - " + e.getFullName(),
                e.getServiceType(),
                customer.getId(),
                e.getProjectLocation() != null && !e.getProjectLocation().isBlank() ? e.getProjectLocation() : "Hyderabad",
                e.getMessage(),
                new BigDecimal("2500000.00"),
                LocalDate.now(),
                LocalDate.now().plusMonths(9),
                "Customer Consultation",
                5,
                "ACTIVE",
                "Converted from enquiry " + e.getEnquiryCode(),
                true
        );
        ProjectDto created = projectWorkflowService.createProject(projReq, actor);
        e.setStatus("CONVERTED");
        e.setConvertedProjectId(created.id());
        enquiryRepo.save(e);
        auditService.logActivity(actor, "CONVERT_ENQUIRY", "Enquiry", e.getId().toString(), "Converted to project " + created.projectCode());
        return created;
    }

    private void applyEmployee(Employee e, EmployeeUpsertRequest req) {
        e.setFullName(req.fullName().trim());
        e.setEmail(req.email().trim().toLowerCase());
        e.setPhone(req.phone().trim());
        e.setAddress(req.address());
        e.setDesignation(req.designation().trim());
        e.setDepartment(req.department().trim());
        e.setJoiningDate(req.joiningDate());
        e.setSalary(req.salary());
        e.setProfileImageUrl(req.profileImageUrl());
        e.setWorkHistory(req.workHistory());
        e.setStatus(req.status() != null && !req.status().isBlank() ? req.status().trim().toUpperCase() : "ACTIVE");
    }

    private void applyCustomer(Customer c, CustomerUpsertRequest req) {
        c.setFullName(req.fullName().trim());
        c.setEmail(req.email().trim().toLowerCase());
        c.setPhone(req.phone().trim());
        c.setAddress(req.address());
        c.setCity(req.city());
        c.setStatus(req.status() != null && !req.status().isBlank() ? req.status().trim().toUpperCase() : "ACTIVE");
        c.setNotes(req.notes());
    }

    public EmployeeDto toEmployeeDto(Employee e) {
        List<String> assigned = assignmentRepo.findByEmployeeId(e.getId()).stream()
                .map(a -> a.getProject().getTitle() + " (" + a.getRoleOnProject() + ")")
                .toList();
        return new EmployeeDto(e.getId(), e.getEmployeeCode(), e.getFullName(), e.getEmail(), e.getPhone(),
                e.getAddress(), e.getDesignation(), e.getDepartment(), e.getJoiningDate(), e.getSalary(),
                e.getProfileImageUrl(), e.getWorkHistory(), e.getStatus(), assigned);
    }

    public CustomerDto toCustomerDto(Customer c) {
        return new CustomerDto(c.getId(), c.getCustomerCode(), c.getFullName(), c.getEmail(), c.getPhone(),
                c.getAddress(), c.getCity(), c.getStatus(), c.getNotes(), c.getCreatedAt());
    }

    public EnquiryDto toEnquiryDto(Enquiry e) {
        return new EnquiryDto(e.getId(), e.getEnquiryCode(),
                e.getCustomer() != null ? e.getCustomer().getId() : null,
                e.getFullName(), e.getEmail(), e.getPhone(), e.getServiceType(), e.getProjectLocation(),
                e.getEstimatedBudget(), e.getMessage(), e.getStatus(),
                e.getAssignedEmployee() != null ? e.getAssignedEmployee().getId() : null,
                e.getAssignedEmployee() != null ? e.getAssignedEmployee().getFullName() : null,
                e.getFollowUpDate(), e.getInternalNotes(), e.getConvertedProjectId(), e.getCreatedAt());
    }
}
