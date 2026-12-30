package com.sbconstructions.config;

import com.sbconstructions.entity.*;
import com.sbconstructions.repository.*;
import com.sbconstructions.service.ProjectWorkflowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

@Component
public class BootstrapDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapDataInitializer.class);

    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final ServiceOfferingRepository serviceRepo;
    private final PortfolioProjectRepository portfolioRepo;
    private final TestimonialRepository testimonialRepo;
    private final EmployeeRepository employeeRepo;
    private final CustomerRepository customerRepo;
    private final ProjectRepository projectRepo;
    private final ProjectWorkflowService projectWorkflowService;
    private final SiteSettingRepository settingRepo;
    private final PasswordEncoder passwordEncoder;
    private final String bootstrapAdminEmail;
    private final String bootstrapAdminPassword;
    private final String bootstrapAdminName;

    public BootstrapDataInitializer(
            RoleRepository roleRepo, UserRepository userRepo, ServiceOfferingRepository serviceRepo,
            PortfolioProjectRepository portfolioRepo, TestimonialRepository testimonialRepo,
            EmployeeRepository employeeRepo, CustomerRepository customerRepo, ProjectRepository projectRepo,
            ProjectWorkflowService projectWorkflowService, SiteSettingRepository settingRepo,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.admin-email:}") String bootstrapAdminEmail,
            @Value("${app.bootstrap.admin-password:}") String bootstrapAdminPassword,
            @Value("${app.bootstrap.admin-name:SB Constructions Administrator}") String bootstrapAdminName
    ) {
        this.roleRepo = roleRepo;
        this.userRepo = userRepo;
        this.serviceRepo = serviceRepo;
        this.portfolioRepo = portfolioRepo;
        this.testimonialRepo = testimonialRepo;
        this.employeeRepo = employeeRepo;
        this.customerRepo = customerRepo;
        this.projectRepo = projectRepo;
        this.projectWorkflowService = projectWorkflowService;
        this.settingRepo = settingRepo;
        this.passwordEncoder = passwordEncoder;
        this.bootstrapAdminEmail = bootstrapAdminEmail;
        this.bootstrapAdminPassword = bootstrapAdminPassword;
        this.bootstrapAdminName = bootstrapAdminName;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role adminRole = roleRepo.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepo.save(new Role("ROLE_ADMIN", "Enterprise Administrator")));
        roleRepo.findByName("ROLE_CUSTOMER")
                .orElseGet(() -> roleRepo.save(new Role("ROLE_CUSTOMER", "Customer Portal User")));

        // Secure env-driven first-admin bootstrap (never hardcode admin credentials)
        if (userRepo.countAdmins() == 0 && bootstrapAdminEmail != null && !bootstrapAdminEmail.isBlank()
                && bootstrapAdminPassword != null && !bootstrapAdminPassword.isBlank()) {
            User admin = new User();
            admin.setFullName(bootstrapAdminName);
            admin.setEmail(bootstrapAdminEmail.trim().toLowerCase());
            admin.setPasswordHash(passwordEncoder.encode(bootstrapAdminPassword));
            admin.setEmailVerified(true);
            admin.setActive(true);
            admin.setRoles(new HashSet<>(List.of(adminRole)));
            userRepo.save(admin);
            log.info("Initialized bootstrap administrator account from environment: {}", admin.getEmail());
        } else if (userRepo.countAdmins() == 0) {
            log.warn("No administrator exists yet. Complete one-time setup at /admin/setup or configure BOOTSTRAP_ADMIN_EMAIL & BOOTSTRAP_ADMIN_PASSWORD.");
        }

        if (settingRepo.count() == 0) {
            settingRepo.saveAll(List.of(
                    new SiteSetting("companyName", "SB CONSTRUCTIONS"),
                    new SiteSetting("tagline", "Bespoke Architecture, Structural Precision & Turnkey Luxury Homes"),
                    new SiteSetting("founderName", "Founder & Managing Director"),
                    new SiteSetting("founderTitle", "Principal Architect & Managing Director, SB Constructions"),
                    new SiteSetting("founderQuote", "Every landmark begins with disciplined structural engineering, timeless architectural proportion, and complete transparency with the families and enterprises who trust us."),
                    new SiteSetting("phone", "+91 90005 24501"),
                    new SiteSetting("whatsapp", "919000524501"),
                    new SiteSetting("email", "contact@sbconstructions.in"),
                    new SiteSetting("address", "Level 4, Jubilee Enclave, HITEC City, Hyderabad, Telangana 500081")
            ));
        }

        if (serviceRepo.count() == 0) {
            seedServices();
        }
        if (portfolioRepo.count() == 0) {
            seedPortfolio();
        }
        if (testimonialRepo.count() == 0) {
            seedTestimonials();
        }
        if (employeeRepo.count() == 0) {
            seedTeam();
        }
    }

    private void seedServices() {
        List<String[]> data = List.of(
                new String[]{"architectural-house-planning", "Architectural House Planning", "Architecture", "Vastu-compliant master spatial layouts tailored to plot geometry, sunlight, and airflow.", "Our principal architects translate your lifestyle aspirations into precision-engineered spatial blueprints. Includes site analysis, zoning compliance, natural ventilation studies, Vastu alignment, and concept iterations.", "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=900&q=80", "From INR 45 / sq.ft"},
                new String[]{"2d-floor-plans", "2D Floor Plans & Working Drawings", "Design", "Detailed dimensional layouts, furniture zoning, electrical, plumbing, and municipal sanction drawings.", "Production-ready CAD working drawings covering center-line layouts, column grids, masonry dimensions, staircase details, electrical/HVAC layouts, and municipal approval documentation.", "https://images.unsplash.com/photo-1503387762-592deb58ef4e?w=900&q=80", "From INR 25 / sq.ft"},
                new String[]{"3d-elevation-design", "3D Elevation & Photorealistic Visualization", "Visualization", "Contemporary luxury facade modeling, day-night lighting renders, and architectural walkthroughs.", "Experience your home before ground-breaking with photorealistic 3D exterior elevations, facade material boards, landscape lighting simulations, and cinematic walkthrough renders.", "https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?w=900&q=80", "From INR 18,000 / view"},
                new String[]{"interior-design", "Luxury Interior Design", "Interiors", "Bespoke modular kitchens, Italian marble finishes, acoustic ceilings, and custom millwork.", "End-to-end luxury interior architecture encompassing space planning, custom joinery, lighting design, soft furnishings, stone cladding, and turnkey site execution.", "https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=900&q=80", "From INR 1,450 / sq.ft"},
                new String[]{"exterior-design", "Exterior & Landscape Design", "Exteriors", "Architectural facades, courtyard decks, infinity water features, and architectural lighting.", "Curated exterior architecture uniting natural stone, fluted timber cladding, pergola decks, compound wall aesthetics, and low-maintenance tropical landscaping.", "https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?w=900&q=80", "Custom Quote"},
                new String[]{"residential-construction", "Residential Construction", "Construction", "Custom villas, duplex residences, and boutique apartment complexes built to IS standards.", "Complete civil execution with Fe550D steel, M25/M30 grade concrete, laser-leveled plastering, waterproofing assurance, and stage-wise quality inspections.", "https://images.unsplash.com/photo-1600585154526-990dced4db0d?w=900&q=80", "From INR 2,150 / sq.ft"},
                new String[]{"commercial-construction", "Commercial Construction", "Construction", "Grade-A office suites, retail showrooms, hospitality venues, and institutional spaces.", "High-load structural execution, fire-safety compliance, glass curtain-wall facades, MEP integration, and milestone-driven delivery schedules.", "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=900&q=80", "From INR 2,400 / sq.ft"},
                new String[]{"contractor-services", "General Contractor Services", "Construction", "Verified civil, masonry, MEP, and finishing teams backed by daily site supervision.", "Dedicated site engineers and vetted trade contractors providing transparent material procurement, labour management, and rigorous safety compliance.", "https://images.unsplash.com/photo-1504307651254-35680f356dfd?w=900&q=80", "Milestone Billing"},
                new String[]{"turnkey-construction", "Turnkey Home Solutions", "Turnkey", "Single-point accountability from soil test and architecture to key handover.", "Zero-stress turnkey delivery covering architectural design, government approvals, structural execution, bespoke interiors, and 10-year structural warranty with live digital portal tracking.", "https://images.unsplash.com/photo-1600566753376-12c8ab7fb75b?w=900&q=80", "From INR 2,650 / sq.ft"},
                new String[]{"renovation-remodeling", "Renovation & Remodeling", "Renovation", "Structural retrofitting, facade modernization, and complete luxury interior transformations.", "Transform existing residences and commercial interiors with minimal structural disruption, upgraded electrical/plumbing infrastructure, and contemporary architectural finishes.", "https://images.unsplash.com/photo-1600573472592-401b489a3cdc?w=900&q=80", "Custom Quote"},
                new String[]{"structural-engineering", "Structural Design & Engineering", "Engineering", "Seismic-resistant RCC & steel structural engineering with STAAD/ETABS analysis.", "Certified structural engineers delivering soil bearing assessments, foundation designs, bar-bending schedules, and IS-code compliant reinforcement drawings.", "https://images.unsplash.com/photo-1541888946425-d81bb19240f5?w=900&q=80", "From INR 30 / sq.ft"},
                new String[]{"estimation-consultation", "Project Estimation & Consultation", "Advisory", "Detailed BOQs, material cost forecasting, feasibility audits, and value engineering.", "Itemized Bill of Quantities (BOQ), cash-flow scheduling, material optimization, and technical due-diligence consultations before you commit capital.", "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=900&q=80", "From INR 15,000"}
        );
        for (int i = 0; i < data.size(); i++) {
            String[] d = data.get(i);
            ServiceOffering s = new ServiceOffering();
            s.setSlug(d[0]);
            s.setTitle(d[1]);
            s.setCategory(d[2]);
            s.setShortDescription(d[3]);
            s.setFullDescription(d[4]);
            s.setImageUrl(d[5]);
            s.setStartingPriceLabel(d[6]);
            s.setDisplayOrder(i + 1);
            s.setPublished(true);
            serviceRepo.save(s);
        }
    }

    private void seedPortfolio() {
        PortfolioProject p1 = buildPortfolio("the-aurelia-residence", "The Aurelia Courtyard Villa", "Residential", "Jubilee Hills, Hyderabad",
                "A 6,400 sq.ft contemporary luxury residence featuring cantilevered travertine volumes, a double-height atrium courtyard, and bespoke Italian marble interiors.",
                "6,400 sq.ft Built-up | Cantilevered Pool Deck | Automated Smart Lighting | 100% Vastu Compliant",
                "https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?w=1100&q=80",
                "https://images.unsplash.com/photo-1503387762-592deb58ef4e?w=900&q=80",
                "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=900&q=80",
                "https://images.unsplash.com/photo-1503387762-592deb58ef4e?w=900&q=80",
                "https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?w=900&q=80",
                "6,400 sq.ft", "COMPLETED", LocalDate.of(2025, 11, 15), true);

        PortfolioProject p2 = buildPortfolio("veridian-commercial-tower", "Veridian Corporate Pavilion", "Commercial", "Financial District, Hyderabad",
                "A 24,000 sq.ft Grade-A architectural office tower designed with double-glazed acoustic facades, biophilic terraces, and column-free executive floors.",
                "24,000 sq.ft Commercial | LEED-Inspired Glazing | Post-Tensioned Slabs | Turnkey Delivery",
                "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=1100&q=80",
                "https://images.unsplash.com/photo-1541888946425-d81bb19240f5?w=900&q=80",
                "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=900&q=80",
                null, "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=900&q=80",
                "24,000 sq.ft", "COMPLETED", LocalDate.of(2025, 7, 20), true);

        PortfolioProject p3 = buildPortfolio("solaris-penthouse-interiors", "Solaris Penthouse Interiors", "Interior Design", "Banjara Hills, Hyderabad",
                "Warm minimalist penthouse interior transformation integrating fluted walnut paneling, brass inlays, monolithic quartzite islands, and circadian lighting.",
                "4,200 sq.ft Interiors | Custom Italian Millwork | Acoustic Home Theatre | Completed in 4 Months",
                "https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=1100&q=80",
                "https://images.unsplash.com/photo-1600573472592-401b489a3cdc?w=900&q=80",
                "https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=900&q=80",
                null, "https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=900&q=80",
                "4,200 sq.ft", "COMPLETED", LocalDate.of(2026, 2, 10), true);

        PortfolioProject p4 = buildPortfolio("kensington-turnkey-duplex", "Kensington Turnkey Duplex", "Turnkey", "Kokapet, Hyderabad",
                "Ground + 2 luxury turnkey family home with private elevator core, landscaped terrace lounge, rainwater harvesting, and solar rooftop readiness.",
                "5,100 sq.ft Turnkey | Private Elevator | Solar Ready | Delivered On Schedule",
                "https://images.unsplash.com/photo-1600585154526-990dced4db0d?w=1100&q=80",
                null, null, null, "https://images.unsplash.com/photo-1600566753376-12c8ab7fb75b?w=900&q=80",
                "5,100 sq.ft", "ONGOING", LocalDate.of(2027, 4, 30), true);

        portfolioRepo.saveAll(List.of(p1, p2, p3, p4));
    }

    private PortfolioProject buildPortfolio(String slug, String title, String cat, String loc, String desc,
                                            String highlights, String cover, String before, String after,
                                            String floor, String render3d, String area, String status,
                                            LocalDate date, boolean featured) {
        PortfolioProject p = new PortfolioProject();
        p.setSlug(slug);
        p.setTitle(title);
        p.setCategory(cat);
        p.setLocation(loc);
        p.setDescription(desc);
        p.setHighlights(highlights);
        p.setCoverImageUrl(cover);
        p.setBeforeImageUrl(before);
        p.setAfterImageUrl(after);
        p.setFloorPlanUrl(floor);
        p.setRender3dUrl(render3d);
        p.setAreaSqft(area);
        p.setProjectStatus(status);
        p.setCompletionDate(date);
        p.setFeatured(featured);
        p.setPublished(true);
        return p;
    }

    private void seedTestimonials() {
        testimonialRepo.saveAll(List.of(
                makeTestimonial("Dr. Raghavendra Rao", "The Aurelia Courtyard Villa", "Jubilee Hills, Hyderabad", 5,
                        "SB Constructions delivered our dream villa with extraordinary structural quality and zero hidden costs. Tracking every milestone and drawing in their portal made the entire journey effortless."),
                makeTestimonial("Anitha & Suresh Reddy", "Kensington Turnkey Duplex", "Kokapet, Hyderabad", 5,
                        "From 2D Vastu planning and 3D elevations to interior handover, the professionalism of the engineering team exceeded every expectation."),
                makeTestimonial("Vikramaditya Mehta", "Veridian Corporate Pavilion", "Financial District, Hyderabad", 5,
                        "Their project management discipline, transparent BOQ quotations, and on-time structural execution set a new benchmark for commercial construction.")
        ));
    }

    private Testimonial makeTestimonial(String name, String proj, String loc, int rating, String quote) {
        Testimonial t = new Testimonial();
        t.setClientName(name);
        t.setProjectTitle(proj);
        t.setLocation(loc);
        t.setRating(rating);
        t.setQuote(quote);
        t.setPublished(true);
        return t;
    }

    private void seedTeam() {
        employeeRepo.saveAll(List.of(
                makeEmp("SBE-1001", "Ar. Meenakshi Sundaram", "meenakshi@sbconstructions.in", "+91 9848100001", "Architect", "Architecture & Planning", new BigDecimal("1400000"), "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=400&q=80"),
                makeEmp("SBE-1002", "Er. Rajeshwar Kulkarni", "rajeshwar@sbconstructions.in", "+91 9848100002", "Civil Engineer", "Structural Engineering", new BigDecimal("1250000"), "https://images.unsplash.com/photo-1560250097-0b93528c311a?w=400&q=80"),
                makeEmp("SBE-1003", "Kavya Deshmukh", "kavya@sbconstructions.in", "+91 9848100003", "Interior Designer", "Luxury Interiors", new BigDecimal("1100000"), "https://images.unsplash.com/photo-1580489944761-15a19d654956?w=400&q=80"),
                makeEmp("SBE-1004", "Praveen Naidu", "praveen@sbconstructions.in", "+91 9848100004", "Project Manager", "Turnkey Execution", new BigDecimal("1350000"), "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?w=400&q=80"),
                makeEmp("SBE-1005", "Srinivas Goud", "srinivas@sbconstructions.in", "+91 9848100005", "Site Engineer", "Site Operations", new BigDecimal("820000"), "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400&q=80")
        ));
    }

    private Employee makeEmp(String code, String name, String email, String phone, String desig, String dept, BigDecimal salary, String img) {
        Employee e = new Employee();
        e.setEmployeeCode(code);
        e.setFullName(name);
        e.setEmail(email);
        e.setPhone(phone);
        e.setDesignation(desig);
        e.setDepartment(dept);
        e.setJoiningDate(LocalDate.of(2023, 6, 1));
        e.setSalary(salary);
        e.setProfileImageUrl(img);
        e.setStatus("ACTIVE");
        return e;
    }
}
