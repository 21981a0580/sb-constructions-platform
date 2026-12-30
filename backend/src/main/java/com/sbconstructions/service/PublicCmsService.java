package com.sbconstructions.service;

import com.sbconstructions.dto.ApiDtos.*;
import com.sbconstructions.entity.*;
import com.sbconstructions.exception.ApiException;
import com.sbconstructions.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class PublicCmsService {

    private final ServiceOfferingRepository serviceRepo;
    private final PortfolioProjectRepository portfolioRepo;
    private final TestimonialRepository testimonialRepo;
    private final EmployeeRepository employeeRepo;
    private final EnquiryRepository enquiryRepo;
    private final SiteSettingRepository settingRepo;
    private final AuditNotificationService auditService;

    public PublicCmsService(ServiceOfferingRepository serviceRepo, PortfolioProjectRepository portfolioRepo,
                            TestimonialRepository testimonialRepo, EmployeeRepository employeeRepo,
                            EnquiryRepository enquiryRepo, SiteSettingRepository settingRepo,
                            AuditNotificationService auditService) {
        this.serviceRepo = serviceRepo;
        this.portfolioRepo = portfolioRepo;
        this.testimonialRepo = testimonialRepo;
        this.employeeRepo = employeeRepo;
        this.enquiryRepo = enquiryRepo;
        this.settingRepo = settingRepo;
        this.auditService = auditService;
    }

    public List<ServiceDto> listPublicServices() {
        return serviceRepo.findByPublishedTrueOrderByDisplayOrderAsc().stream().map(this::toServiceDto).toList();
    }

    public ServiceDto getPublicServiceBySlug(String slug) {
        ServiceOffering s = serviceRepo.findBySlug(slug)
                .filter(ServiceOffering::isPublished)
                .orElseThrow(() -> ApiException.notFound("Service not found: " + slug));
        return toServiceDto(s);
    }

    public List<ServiceDto> listAllServicesAdmin() {
        return serviceRepo.findAllByOrderByDisplayOrderAsc().stream().map(this::toServiceDto).toList();
    }

    @Transactional
    public ServiceDto createService(ServiceUpsertRequest req, String actor) {
        ServiceOffering s = new ServiceOffering();
        s.setSlug(toSlug(req.title()) + "-" + UUID.randomUUID().toString().substring(0, 4));
        applyService(s, req);
        s = serviceRepo.save(s);
        auditService.logActivity(actor, "CREATE_SERVICE", "Service", s.getId().toString(), s.getTitle());
        return toServiceDto(s);
    }

    @Transactional
    public ServiceDto updateService(UUID id, ServiceUpsertRequest req, String actor) {
        ServiceOffering s = serviceRepo.findById(id).orElseThrow(() -> ApiException.notFound("Service not found"));
        applyService(s, req);
        s = serviceRepo.save(s);
        auditService.logActivity(actor, "UPDATE_SERVICE", "Service", s.getId().toString(), s.getTitle());
        return toServiceDto(s);
    }

    public List<PortfolioProjectDto> listPublicPortfolio(String category, String search) {
        return portfolioRepo.findByPublishedTrueOrderByFeaturedDescCreatedAtDesc().stream()
                .filter(p -> category == null || category.isBlank() || category.equalsIgnoreCase("ALL")
                        || p.getCategory().equalsIgnoreCase(category))
                .filter(p -> search == null || search.isBlank()
                        || p.getTitle().toLowerCase().contains(search.toLowerCase())
                        || p.getLocation().toLowerCase().contains(search.toLowerCase())
                        || p.getCategory().toLowerCase().contains(search.toLowerCase()))
                .map(this::toPortfolioDto)
                .toList();
    }

    public PortfolioProjectDto getPublicPortfolioProject(String idOrSlug) {
        PortfolioProject p;
        try {
            UUID uuid = UUID.fromString(idOrSlug);
            p = portfolioRepo.findByIdAndPublishedTrue(uuid)
                    .orElseThrow(() -> ApiException.notFound("Portfolio project not found"));
        } catch (IllegalArgumentException e) {
            p = portfolioRepo.findBySlugAndPublishedTrue(idOrSlug)
                    .orElseThrow(() -> ApiException.notFound("Portfolio project not found"));
        }
        return toPortfolioDto(p);
    }

    public List<PortfolioProjectDto> listAllPortfolioAdmin() {
        return portfolioRepo.findAllByOrderByCreatedAtDesc().stream().map(this::toPortfolioDto).toList();
    }

    @Transactional
    public PortfolioProjectDto createPortfolio(PortfolioUpsertRequest req, String actor) {
        PortfolioProject p = new PortfolioProject();
        p.setSlug(toSlug(req.title()) + "-" + UUID.randomUUID().toString().substring(0, 4));
        applyPortfolio(p, req);
        p = portfolioRepo.save(p);
        auditService.logActivity(actor, "CREATE_PORTFOLIO", "PortfolioProject", p.getId().toString(), p.getTitle());
        return toPortfolioDto(p);
    }

    @Transactional
    public PortfolioProjectDto updatePortfolio(UUID id, PortfolioUpsertRequest req, String actor) {
        PortfolioProject p = portfolioRepo.findById(id).orElseThrow(() -> ApiException.notFound("Portfolio item not found"));
        applyPortfolio(p, req);
        p = portfolioRepo.save(p);
        auditService.logActivity(actor, "UPDATE_PORTFOLIO", "PortfolioProject", p.getId().toString(), p.getTitle());
        return toPortfolioDto(p);
    }

    @Transactional
    public void deletePortfolio(UUID id, String actor) {
        portfolioRepo.deleteById(id);
        auditService.logActivity(actor, "DELETE_PORTFOLIO", "PortfolioProject", id.toString(), "Portfolio project removed");
    }

    /** Public team endpoint: STRICTLY omits salary, phone, email, and address. */
    public List<PublicTeamMemberDto> listPublicTeam() {
        return employeeRepo.findByDeletedFalseAndStatusIgnoreCaseOrderByFullNameAsc("ACTIVE").stream()
                .map(e -> new PublicTeamMemberDto(e.getFullName(), e.getDesignation(), e.getDepartment(), e.getProfileImageUrl()))
                .toList();
    }

    public List<TestimonialDto> listPublicTestimonials() {
        return testimonialRepo.findByPublishedTrueOrderByCreatedAtDesc().stream().map(this::toTestimonialDto).toList();
    }

    public List<TestimonialDto> listAllTestimonialsAdmin() {
        return testimonialRepo.findAllByOrderByCreatedAtDesc().stream().map(this::toTestimonialDto).toList();
    }

    @Transactional
    public TestimonialDto createTestimonial(TestimonialRequest req, String actor) {
        Testimonial t = new Testimonial();
        t.setClientName(req.clientName().trim());
        t.setProjectTitle(req.projectTitle());
        t.setLocation(req.location());
        t.setRating(req.rating() != null ? req.rating() : 5);
        t.setQuote(req.quote().trim());
        t.setPublished(req.published() == null || req.published());
        t = testimonialRepo.save(t);
        auditService.logActivity(actor, "CREATE_TESTIMONIAL", "Testimonial", t.getId().toString(), t.getClientName());
        return toTestimonialDto(t);
    }

    @Transactional
    public void deleteTestimonial(UUID id, String actor) {
        testimonialRepo.deleteById(id);
        auditService.logActivity(actor, "DELETE_TESTIMONIAL", "Testimonial", id.toString(), "Deleted testimonial");
    }

    public Map<String, String> getPublicSettings() {
        Map<String, String> map = new LinkedHashMap<>();
        settingRepo.findAll().forEach(s -> map.put(s.getKey(), s.getValue()));
        return map;
    }

    @Transactional
    public Map<String, String> updateSettings(Map<String, String> updates, String actor) {
        updates.forEach((k, v) -> settingRepo.save(new SiteSetting(k, v == null ? "" : v)));
        auditService.logActivity(actor, "UPDATE_SITE_SETTINGS", "SiteSetting", "bulk", "Updated " + updates.size() + " settings");
        return getPublicSettings();
    }

    @Transactional
    public CustomerEnquiryDto submitPublicEnquiry(PublicEnquiryRequest req) {
        Enquiry e = new Enquiry();
        e.setEnquiryCode("ENQ-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        e.setFullName(req.fullName().trim());
        e.setEmail(req.email().trim().toLowerCase());
        e.setPhone(req.phone().trim());
        e.setServiceType(req.serviceType().trim());
        e.setProjectLocation(req.projectLocation());
        e.setEstimatedBudget(req.estimatedBudget());
        e.setMessage(req.message().trim());
        e.setStatus("NEW");
        e = enquiryRepo.save(e);
        auditService.logActivity(e.getEmail(), "PUBLIC_ENQUIRY", "Enquiry", e.getId().toString(), e.getServiceType());
        return new CustomerEnquiryDto(e.getId(), e.getEnquiryCode(), e.getServiceType(),
                e.getProjectLocation(), e.getEstimatedBudget(), e.getMessage(), e.getStatus(), e.getCreatedAt());
    }

    private void applyService(ServiceOffering s, ServiceUpsertRequest req) {
        s.setTitle(req.title().trim());
        s.setCategory(req.category().trim());
        s.setShortDescription(req.shortDescription().trim());
        s.setFullDescription(req.fullDescription().trim());
        s.setImageUrl(req.imageUrl());
        s.setStartingPriceLabel(req.startingPriceLabel());
        s.setDisplayOrder(req.displayOrder() != null ? req.displayOrder() : 0);
        s.setPublished(req.published() == null || req.published());
    }

    private void applyPortfolio(PortfolioProject p, PortfolioUpsertRequest req) {
        p.setTitle(req.title().trim());
        p.setCategory(req.category().trim());
        p.setLocation(req.location().trim());
        p.setDescription(req.description().trim());
        p.setHighlights(req.highlights());
        p.setCoverImageUrl(req.coverImageUrl().trim());
        p.setBeforeImageUrl(req.beforeImageUrl());
        p.setAfterImageUrl(req.afterImageUrl());
        p.setFloorPlanUrl(req.floorPlanUrl());
        p.setRender3dUrl(req.render3dUrl());
        p.setAreaSqft(req.areaSqft());
        p.setProjectStatus(req.projectStatus() != null ? req.projectStatus() : "COMPLETED");
        p.setCompletionDate(req.completionDate());
        p.setFeatured(Boolean.TRUE.equals(req.featured()));
        p.setPublished(req.published() == null || req.published());
    }

    private ServiceDto toServiceDto(ServiceOffering s) {
        return new ServiceDto(s.getId(), s.getSlug(), s.getTitle(), s.getCategory(), s.getShortDescription(),
                s.getFullDescription(), s.getImageUrl(), s.getStartingPriceLabel(), s.getDisplayOrder(), s.isPublished());
    }

    private PortfolioProjectDto toPortfolioDto(PortfolioProject p) {
        var imgs = p.getImages().stream()
                .sorted(Comparator.comparing(PortfolioImage::getDisplayOrder))
                .map(i -> new PortfolioImageDto(i.getId(), i.getImageUrl(), i.getCaption(), i.getImageType(), i.getDisplayOrder()))
                .toList();
        return new PortfolioProjectDto(p.getId(), p.getSlug(), p.getTitle(), p.getCategory(), p.getLocation(),
                p.getDescription(), p.getHighlights(), p.getCoverImageUrl(), p.getBeforeImageUrl(),
                p.getAfterImageUrl(), p.getFloorPlanUrl(), p.getRender3dUrl(), p.getAreaSqft(),
                p.getProjectStatus(), p.getCompletionDate(), p.isFeatured(), p.isPublished(), imgs);
    }

    private TestimonialDto toTestimonialDto(Testimonial t) {
        return new TestimonialDto(t.getId(), t.getClientName(), t.getProjectTitle(), t.getLocation(), t.getRating(), t.getQuote(), t.isPublished());
    }

    private String toSlug(String input) {
        return input.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
