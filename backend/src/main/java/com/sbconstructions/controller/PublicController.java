package com.sbconstructions.controller;

import com.sbconstructions.dto.ApiDtos.*;
import com.sbconstructions.service.PublicCmsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/public")
public class PublicController {

    private final PublicCmsService cmsService;

    public PublicController(PublicCmsService cmsService) {
        this.cmsService = cmsService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "sb-constructions-platform");
    }

    @GetMapping("/services")
    public List<ServiceDto> services() {
        return cmsService.listPublicServices();
    }

    @GetMapping("/services/{slug}")
    public ServiceDto serviceBySlug(@PathVariable String slug) {
        return cmsService.getPublicServiceBySlug(slug);
    }

    @GetMapping("/projects")
    public List<PortfolioProjectDto> projects(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search
    ) {
        return cmsService.listPublicPortfolio(category, search);
    }

    @GetMapping("/projects/{idOrSlug}")
    public PortfolioProjectDto projectDetail(@PathVariable String idOrSlug) {
        return cmsService.getPublicPortfolioProject(idOrSlug);
    }

    @GetMapping("/team")
    public List<PublicTeamMemberDto> team() {
        return cmsService.listPublicTeam();
    }

    @GetMapping("/testimonials")
    public List<TestimonialDto> testimonials() {
        return cmsService.listPublicTestimonials();
    }

    @GetMapping("/settings")
    public Map<String, String> settings() {
        return cmsService.getPublicSettings();
    }

    @PostMapping("/enquiries")
    public ResponseEntity<CustomerEnquiryDto> submitEnquiry(@Valid @RequestBody PublicEnquiryRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cmsService.submitPublicEnquiry(req));
    }
}
