package com.sbconstructions.service;

import com.sbconstructions.dto.ApiDtos.*;
import com.sbconstructions.entity.*;
import com.sbconstructions.exception.ApiException;
import com.sbconstructions.repository.*;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ProjectWorkflowService {

    public static final List<String> STANDARD_22_STAGES = List.of(
            "Initial Enquiry", "Customer Consultation", "Site Inspection", "Requirement Gathering",
            "Architectural Planning", "2D Design", "3D Visualization", "Design Approval",
            "Cost Estimation", "Quotation", "Contract Agreement", "Site Preparation",
            "Foundation", "Structural Work", "Brickwork", "Roofing",
            "Electrical Work", "Plumbing", "Interior Design", "Painting and Finishing",
            "Quality Inspection", "Final Handover"
    );

    private final ProjectRepository projectRepo;
    private final CustomerRepository customerRepo;
    private final EmployeeRepository employeeRepo;
    private final ProjectAssignmentRepository assignmentRepo;
    private final ProjectMilestoneRepository milestoneRepo;
    private final ProjectUpdateRepository updateRepo;
    private final ProjectDocumentRepository documentRepo;
    private final ArchitecturalDesignRepository designRepo;
    private final FileStorageService fileStorageService;
    private final AuditNotificationService auditService;

    public ProjectWorkflowService(ProjectRepository projectRepo, CustomerRepository customerRepo,
                                  EmployeeRepository employeeRepo, ProjectAssignmentRepository assignmentRepo,
                                  ProjectMilestoneRepository milestoneRepo, ProjectUpdateRepository updateRepo,
                                  ProjectDocumentRepository documentRepo, ArchitecturalDesignRepository designRepo,
                                  FileStorageService fileStorageService, AuditNotificationService auditService) {
        this.projectRepo = projectRepo;
        this.customerRepo = customerRepo;
        this.employeeRepo = employeeRepo;
        this.assignmentRepo = assignmentRepo;
        this.milestoneRepo = milestoneRepo;
        this.updateRepo = updateRepo;
        this.documentRepo = documentRepo;
        this.designRepo = designRepo;
        this.fileStorageService = fileStorageService;
        this.auditService = auditService;
    }

    public List<ProjectDto> listAllProjectsAdmin() {
        return projectRepo.findByDeletedFalseOrderByCreatedAtDesc().stream()
                .map(p -> toProjectDto(p, true))
                .toList();
    }

    public ProjectDto getProjectAdmin(UUID id) {
        Project p = projectRepo.findByIdAndDeletedFalse(id).orElseThrow(() -> ApiException.notFound("Project not found"));
        return toProjectDto(p, true);
    }

    public List<ProjectDto> listProjectsForCustomer(Customer customer) {
        return projectRepo.findByCustomerIdAndDeletedFalseOrderByCreatedAtDesc(customer.getId()).stream()
                .map(p -> toProjectDto(p, false))
                .toList();
    }

    public ProjectDto getProjectForCustomer(UUID projectId, Customer customer) {
        Project p = projectRepo.findByIdAndCustomerIdAndDeletedFalse(projectId, customer.getId())
                .orElseThrow(() -> ApiException.notFound("Project not found"));
        return toProjectDto(p, false);
    }

    @Transactional
    public ProjectDto createProject(ProjectUpsertRequest req, String actor) {
        Customer customer = customerRepo.findByIdAndDeletedFalse(req.customerId())
                .orElseThrow(() -> ApiException.notFound("Customer not found"));
        Project p = new Project();
        p.setProjectCode("SBP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        p.setTitle(req.title().trim());
        p.setCategory(req.category().trim());
        p.setCustomer(customer);
        p.setLocation(req.location().trim());
        p.setDescription(req.description());
        p.setBudget(req.budget());
        p.setStartDate(req.startDate() != null ? req.startDate() : LocalDate.now());
        p.setTargetEndDate(req.targetEndDate());
        p.setCurrentStage(req.currentStage() != null && !req.currentStage().isBlank() ? req.currentStage() : STANDARD_22_STAGES.get(0));
        p.setProgressPercent(req.progressPercent() != null ? req.progressPercent() : 0);
        p.setStatus(req.status() != null && !req.status().isBlank() ? req.status().toUpperCase() : "PLANNING");
        p.setInternalNotes(req.internalNotes());
        p = projectRepo.save(p);

        if (req.initialize22Stages() == null || req.initialize22Stages()) {
            seed22Milestones(p);
        }

        auditService.logActivity(actor, "CREATE_PROJECT", "Project", p.getId().toString(), p.getTitle());
        auditService.notifyUser(customer.getUser(), "New Project Created", "Project '" + p.getTitle() + "' has been initiated in your SB Constructions portal.", "PROJECT");
        return toProjectDto(p, true);
    }

    @Transactional
    public ProjectDto updateProject(UUID id, ProjectUpsertRequest req, String actor) {
        Project p = projectRepo.findByIdAndDeletedFalse(id).orElseThrow(() -> ApiException.notFound("Project not found"));
        p.setTitle(req.title().trim());
        p.setCategory(req.category().trim());
        p.setLocation(req.location().trim());
        p.setDescription(req.description());
        p.setBudget(req.budget());
        if (req.startDate() != null) p.setStartDate(req.startDate());
        if (req.targetEndDate() != null) p.setTargetEndDate(req.targetEndDate());
        if (req.currentStage() != null) p.setCurrentStage(req.currentStage());
        if (req.progressPercent() != null) p.setProgressPercent(req.progressPercent());
        if (req.status() != null) p.setStatus(req.status().toUpperCase());
        p.setInternalNotes(req.internalNotes());
        p = projectRepo.save(p);
        auditService.logActivity(actor, "UPDATE_PROJECT", "Project", p.getId().toString(), "Progress: " + p.getProgressPercent() + "%");
        return toProjectDto(p, true);
    }

    @Transactional
    public ProjectDto assignEmployee(UUID projectId, AssignEmployeeRequest req, String actor) {
        Project p = projectRepo.findByIdAndDeletedFalse(projectId).orElseThrow(() -> ApiException.notFound("Project not found"));
        Employee emp = employeeRepo.findByIdAndDeletedFalse(req.employeeId()).orElseThrow(() -> ApiException.notFound("Employee not found"));
        if (!assignmentRepo.existsByProjectIdAndEmployeeId(projectId, emp.getId())) {
            ProjectAssignment pa = new ProjectAssignment();
            pa.setProject(p);
            pa.setEmployee(emp);
            pa.setRoleOnProject(req.roleOnProject().trim());
            assignmentRepo.save(pa);
            auditService.logActivity(actor, "ASSIGN_EMPLOYEE", "Project", p.getId().toString(), emp.getFullName() + " as " + req.roleOnProject());
        }
        return toProjectDto(p, true);
    }

    @Transactional
    public MilestoneDto updateMilestone(UUID milestoneId, MilestoneUpdateRequest req, String actor) {
        ProjectMilestone m = milestoneRepo.findById(milestoneId).orElseThrow(() -> ApiException.notFound("Milestone not found"));
        if (req.status() != null) m.setStatus(req.status().toUpperCase());
        if (req.progressPercent() != null) m.setProgressPercent(req.progressPercent());
        if (req.dueDate() != null) m.setDueDate(req.dueDate());
        if (req.description() != null) m.setDescription(req.description());
        m = milestoneRepo.save(m);

        // Recalculate project overall progress and current stage
        Project p = m.getProject();
        List<ProjectMilestone> all = milestoneRepo.findByProjectIdOrderByStageOrderAsc(p.getId());
        if (!all.isEmpty()) {
            int avg = (int) Math.round(all.stream().mapToInt(ProjectMilestone::getProgressPercent).average().orElse(0));
            p.setProgressPercent(avg);
            all.stream().filter(ms -> !"COMPLETED".equalsIgnoreCase(ms.getStatus())).findFirst()
                    .ifPresentOrElse(ms -> p.setCurrentStage(ms.getStageName()), () -> {
                        p.setCurrentStage("Final Handover");
                        p.setStatus("COMPLETED");
                    });
            projectRepo.save(p);
        }

        auditService.logActivity(actor, "UPDATE_MILESTONE", "ProjectMilestone", m.getId().toString(), m.getStageName() + " -> " + m.getStatus());
        auditService.notifyUser(p.getCustomer().getUser(), "Milestone Updated: " + m.getStageName(),
                "Stage '" + m.getStageName() + "' on " + p.getTitle() + " is now " + m.getStatus() + " (" + m.getProgressPercent() + "%).", "PROJECT");
        return toMilestoneDto(m);
    }

    @Transactional
    public ProjectUpdateDto addProjectUpdate(UUID projectId, ProjectUpdateCreateRequest req, String actor) {
        Project p = projectRepo.findByIdAndDeletedFalse(projectId).orElseThrow(() -> ApiException.notFound("Project not found"));
        ProjectUpdate u = new ProjectUpdate();
        u.setProject(p);
        u.setTitle(req.title().trim());
        u.setContent(req.content().trim());
        u.setPhotoUrl(req.photoUrl());
        u.setCustomerVisible(req.customerVisible() == null || req.customerVisible());
        u.setCreatedBy(actor);
        u = updateRepo.save(u);
        if (u.isCustomerVisible()) {
            auditService.notifyUser(p.getCustomer().getUser(), "Project Update: " + u.getTitle(), u.getContent(), "PROJECT");
        }
        return toUpdateDto(u);
    }

    // ===== ARCHITECTURAL DESIGNS & DOCUMENTS =====
    @Transactional
    public ArchitecturalDesignDto uploadDesign(UUID projectId, String title, String designType,
                                               Integer versionNumber, boolean sharedWithCustomer,
                                               MultipartFile file, String actor) {
        Project p = projectRepo.findByIdAndDeletedFalse(projectId).orElseThrow(() -> ApiException.notFound("Project not found"));
        FileStorageService.StoredFile stored = fileStorageService.store(file);
        ArchitecturalDesign d = new ArchitecturalDesign();
        d.setProject(p);
        d.setTitle(title.trim());
        d.setDesignType(designType.trim().toUpperCase());
        d.setVersionNumber(versionNumber != null && versionNumber > 0 ? versionNumber : 1);
        d.setApprovalStatus("SUBMITTED_FOR_APPROVAL");
        d.setOriginalFileName(stored.originalFileName());
        d.setStoredFileName(stored.storedFileName());
        d.setContentType(stored.contentType());
        d.setFileSize(stored.fileSize());
        d.setSharedWithCustomer(sharedWithCustomer);
        d.setUploadedBy(actor);
        d = designRepo.save(d);
        auditService.logActivity(actor, "UPLOAD_DESIGN", "ArchitecturalDesign", d.getId().toString(), d.getTitle() + " v" + d.getVersionNumber());
        if (sharedWithCustomer) {
            auditService.notifyUser(p.getCustomer().getUser(), "New Architectural Design Shared", d.getTitle() + " (v" + d.getVersionNumber() + ") is ready for your review.", "DESIGN");
        }
        return toDesignDto(d);
    }

    @Transactional
    public ArchitecturalDesignDto updateDesignStatus(UUID designId, DesignStatusUpdateRequest req, String actor) {
        ArchitecturalDesign d = designRepo.findById(designId).orElseThrow(() -> ApiException.notFound("Design not found"));
        d.setApprovalStatus(req.approvalStatus().trim().toUpperCase());
        if (req.reviewComment() != null) d.setReviewComment(req.reviewComment());
        if (req.sharedWithCustomer() != null) d.setSharedWithCustomer(req.sharedWithCustomer());
        d = designRepo.save(d);
        auditService.logActivity(actor, "UPDATE_DESIGN_STATUS", "ArchitecturalDesign", d.getId().toString(), d.getApprovalStatus());
        auditService.notifyUser(d.getProject().getCustomer().getUser(), "Design Status Updated", d.getTitle() + " is now " + d.getApprovalStatus(), "DESIGN");
        return toDesignDto(d);
    }

    @Transactional
    public ProjectDocumentDto uploadDocument(UUID projectId, String title, String category,
                                             boolean sharedWithCustomer, MultipartFile file, String actor) {
        Project p = projectRepo.findByIdAndDeletedFalse(projectId).orElseThrow(() -> ApiException.notFound("Project not found"));
        FileStorageService.StoredFile stored = fileStorageService.store(file);
        ProjectDocument doc = new ProjectDocument();
        doc.setProject(p);
        doc.setTitle(title.trim());
        doc.setCategory(category.trim().toUpperCase());
        doc.setOriginalFileName(stored.originalFileName());
        doc.setStoredFileName(stored.storedFileName());
        doc.setContentType(stored.contentType());
        doc.setFileSize(stored.fileSize());
        doc.setSharedWithCustomer(sharedWithCustomer);
        doc.setUploadedBy(actor);
        doc = documentRepo.save(doc);
        auditService.logActivity(actor, "UPLOAD_DOCUMENT", "ProjectDocument", doc.getId().toString(), doc.getTitle());
        return toDocumentDto(doc);
    }

    public List<ArchitecturalDesignDto> listAllDesignsAdmin() {
        return designRepo.findAllByOrderByCreatedAtDesc().stream().map(this::toDesignDto).toList();
    }

    public List<ArchitecturalDesignDto> listDesignsForCustomer(Customer customer) {
        return designRepo.findByProjectCustomerIdAndSharedWithCustomerTrueOrderByCreatedAtDesc(customer.getId())
                .stream().map(this::toDesignDto).toList();
    }

    public List<ProjectDocumentDto> listDocumentsForCustomer(Customer customer) {
        return documentRepo.findByProjectCustomerIdAndSharedWithCustomerTrueOrderByCreatedAtDesc(customer.getId())
                .stream().map(this::toDocumentDto).toList();
    }

    public DownloadedFile downloadDesignAdmin(UUID designId) {
        ArchitecturalDesign d = designRepo.findById(designId).orElseThrow(() -> ApiException.notFound("Design not found"));
        return new DownloadedFile(fileStorageService.loadAsResource(d.getStoredFileName()), d.getOriginalFileName(), d.getContentType());
    }

    public DownloadedFile downloadDesignForCustomer(UUID designId, Customer customer) {
        ArchitecturalDesign d = designRepo.findById(designId).orElseThrow(() -> ApiException.notFound("Design not found"));
        if (!d.isSharedWithCustomer() || !d.getProject().getCustomer().getId().equals(customer.getId())) {
            throw ApiException.forbidden("You do not have access to this architectural design");
        }
        return new DownloadedFile(fileStorageService.loadAsResource(d.getStoredFileName()), d.getOriginalFileName(), d.getContentType());
    }

    public DownloadedFile downloadDocumentForCustomer(UUID docId, Customer customer) {
        ProjectDocument d = documentRepo.findById(docId).orElseThrow(() -> ApiException.notFound("Document not found"));
        if (!d.isSharedWithCustomer() || !d.getProject().getCustomer().getId().equals(customer.getId())) {
            throw ApiException.forbidden("You do not have access to this document");
        }
        return new DownloadedFile(fileStorageService.loadAsResource(d.getStoredFileName()), d.getOriginalFileName(), d.getContentType());
    }

    public void seed22Milestones(Project project) {
        LocalDate baseDate = project.getStartDate() != null ? project.getStartDate() : LocalDate.now();
        for (int i = 0; i < STANDARD_22_STAGES.size(); i++) {
            ProjectMilestone m = new ProjectMilestone();
            m.setProject(project);
            m.setStageOrder(i + 1);
            m.setStageName(STANDARD_22_STAGES.get(i));
            m.setDescription("Stage " + (i + 1) + ": " + STANDARD_22_STAGES.get(i) + " deliverables and inspection");
            m.setDueDate(baseDate.plusWeeks((i + 1) * 2L));
            m.setStatus(i == 0 ? "COMPLETED" : i == 1 ? "IN_PROGRESS" : "PENDING");
            m.setProgressPercent(i == 0 ? 100 : i == 1 ? 40 : 0);
            milestoneRepo.save(m);
        }
    }

    public ProjectDto toProjectDto(Project p, boolean includeInternal) {
        var team = assignmentRepo.findByProjectId(p.getId()).stream()
                .map(a -> new ProjectAssignmentDto(a.getId(), a.getEmployee().getId(), a.getEmployee().getFullName(),
                        a.getEmployee().getDesignation(), a.getRoleOnProject()))
                .toList();
        var milestones = milestoneRepo.findByProjectIdOrderByStageOrderAsc(p.getId()).stream()
                .map(this::toMilestoneDto).toList();
        var updates = (includeInternal
                ? updateRepo.findByProjectIdOrderByCreatedAtDesc(p.getId())
                : updateRepo.findByProjectIdAndCustomerVisibleTrueOrderByCreatedAtDesc(p.getId()))
                .stream().map(this::toUpdateDto).toList();
        var docs = (includeInternal
                ? documentRepo.findByProjectIdOrderByCreatedAtDesc(p.getId())
                : documentRepo.findByProjectIdAndSharedWithCustomerTrueOrderByCreatedAtDesc(p.getId()))
                .stream().map(this::toDocumentDto).toList();
        var designs = (includeInternal
                ? designRepo.findByProjectIdOrderByCreatedAtDesc(p.getId())
                : designRepo.findByProjectIdAndSharedWithCustomerTrueOrderByCreatedAtDesc(p.getId()))
                .stream().map(this::toDesignDto).toList();

        return new ProjectDto(
                p.getId(), p.getProjectCode(), p.getTitle(), p.getCategory(),
                p.getCustomer().getId(), p.getCustomer().getFullName(), p.getLocation(), p.getDescription(),
                p.getBudget(), p.getStartDate(), p.getTargetEndDate(),
                p.getCurrentStage(), p.getProgressPercent(), p.getStatus(),
                includeInternal ? p.getInternalNotes() : null,
                team, milestones, updates, docs, designs
        );
    }

    private MilestoneDto toMilestoneDto(ProjectMilestone m) {
        return new MilestoneDto(m.getId(), m.getStageOrder(), m.getStageName(), m.getDescription(),
                m.getDueDate(), m.getStatus(), m.getProgressPercent());
    }

    private ProjectUpdateDto toUpdateDto(ProjectUpdate u) {
        return new ProjectUpdateDto(u.getId(), u.getTitle(), u.getContent(), u.getPhotoUrl(),
                u.isCustomerVisible(), u.getCreatedBy(), u.getCreatedAt());
    }

    private ProjectDocumentDto toDocumentDto(ProjectDocument d) {
        return new ProjectDocumentDto(d.getId(), d.getProject().getId(), d.getProject().getTitle(),
                d.getTitle(), d.getCategory(), d.getOriginalFileName(), d.getContentType(),
                d.getFileSize(), d.isSharedWithCustomer(), d.getUploadedBy(), d.getCreatedAt());
    }

    private ArchitecturalDesignDto toDesignDto(ArchitecturalDesign d) {
        return new ArchitecturalDesignDto(d.getId(), d.getProject().getId(), d.getProject().getTitle(),
                d.getTitle(), d.getDesignType(), d.getVersionNumber(), d.getApprovalStatus(),
                d.getReviewComment(), d.getOriginalFileName(), d.getContentType(), d.getFileSize(),
                d.isSharedWithCustomer(), d.getUploadedBy(), d.getCreatedAt());
    }

    public record DownloadedFile(Resource resource, String fileName, String contentType) {}
}
