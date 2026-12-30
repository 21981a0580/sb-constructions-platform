package com.sbconstructions.service;

import com.sbconstructions.dto.ApiDtos.*;
import com.sbconstructions.entity.*;
import com.sbconstructions.exception.ApiException;
import com.sbconstructions.repository.*;
import com.sbconstructions.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AuditNotificationService auditService;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository,
                       CustomerRepository customerRepository, RefreshTokenRepository refreshTokenRepository,
                       PasswordResetTokenRepository passwordResetTokenRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, AuthenticationManager authenticationManager,
                       AuditNotificationService auditService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.customerRepository = customerRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.auditService = auditService;
    }

    public BootstrapStatusResponse getBootstrapStatus() {
        return new BootstrapStatusResponse(userRepository.countAdmins() > 0);
    }

    @Transactional
    public AuthResponse bootstrapFirstAdmin(BootstrapAdminRequest req) {
        if (userRepository.countAdmins() > 0) {
            throw ApiException.forbidden("Administrator account has already been initialized");
        }
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Email is already registered");
        }
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN", "Enterprise Administrator")));

        User admin = new User();
        admin.setFullName(req.fullName().trim());
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(req.password()));
        admin.setEmailVerified(true);
        admin.setActive(true);
        admin.setRoles(new HashSet<>(List.of(adminRole)));
        admin = userRepository.save(admin);

        auditService.logActivity(email, "ADMIN_BOOTSTRAP", "User", admin.getId().toString(), "First administrator account initialized");
        return issueTokenPair(admin);
    }

    @Transactional
    public AuthResponse registerCustomer(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("An account with this email already exists");
        }
        Role customerRole = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_CUSTOMER", "Customer Portal User")));

        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(email);
        user.setPhone(req.phone().trim());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setEmailVerified(true);
        user.setActive(true);
        user.setRoles(new HashSet<>(List.of(customerRole)));
        user = userRepository.save(user);

        Customer customer = customerRepository.findByEmailIgnoreCaseAndDeletedFalse(email).orElseGet(() -> {
            Customer c = new Customer();
            c.setCustomerCode("SBC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
            c.setEmail(email);
            return c;
        });
        customer.setUser(user);
        customer.setFullName(req.fullName().trim());
        customer.setPhone(req.phone().trim());
        customer.setAddress(req.address());
        customer.setCity(req.city());
        customer.setStatus("ACTIVE");
        customerRepository.save(customer);

        auditService.logActivity(email, "CUSTOMER_REGISTER", "Customer", customer.getId().toString(), "New customer registered");
        auditService.notifyUser(user, "Welcome to SB Constructions", "Your customer portal account is active. You can now track projects, quotations, designs, and invoices.", "SYSTEM");
        return issueTokenPair(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, req.password()));
        User user = userRepository.findByEmailIgnoreCaseAndDeletedFalse(email)
                .orElseThrow(() -> ApiException.unauthorized("Invalid email or password"));
        auditService.logActivity(email, "LOGIN", "User", user.getId().toString(), "User signed in");
        return issueTokenPair(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest req) {
        String hash = jwtService.sha256(req.refreshToken());
        RefreshToken existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> ApiException.unauthorized("Invalid refresh token"));
        if (existing.isRevoked() || existing.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw ApiException.unauthorized("Refresh token has expired or been revoked");
        }
        // Rotate refresh token
        existing.setRevoked(true);
        refreshTokenRepository.save(existing);

        User user = existing.getUser();
        if (!user.isActive() || user.isDeleted()) {
            throw ApiException.unauthorized("Account is inactive");
        }
        return issueTokenPair(user);
    }

    @Transactional
    public void logout(String refreshToken, String actorEmail) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokenRepository.findByTokenHash(jwtService.sha256(refreshToken))
                    .ifPresent(rt -> {
                        rt.setRevoked(true);
                        refreshTokenRepository.save(rt);
                    });
        }
        if (actorEmail != null) {
            userRepository.findByEmailIgnoreCaseAndDeletedFalse(actorEmail).ifPresent(u -> {
                refreshTokenRepository.findByUserIdAndRevokedFalse(u.getId()).forEach(rt -> {
                    rt.setRevoked(true);
                    refreshTokenRepository.save(rt);
                });
            });
            auditService.logActivity(actorEmail, "LOGOUT", "User", null, "User logged out and refresh tokens revoked");
        }
    }

    @Transactional
    public Map<String, String> forgotPassword(ForgotPasswordRequest req) {
        userRepository.findByEmailIgnoreCaseAndDeletedFalse(req.email().trim()).ifPresent(user -> {
            PasswordResetToken prt = new PasswordResetToken();
            prt.setUser(user);
            prt.setToken(UUID.randomUUID().toString());
            prt.setExpiresAt(LocalDateTime.now().plusHours(1));
            passwordResetTokenRepository.save(prt);
            auditService.logActivity(user.getEmail(), "PASSWORD_RESET_REQUEST", "User", user.getId().toString(), "Password reset token issued");
        });
        return Map.of("message", "If an account exists for that email, password reset instructions have been issued.");
    }

    @Transactional
    public Map<String, String> resetPassword(ResetPasswordRequest req) {
        PasswordResetToken prt = passwordResetTokenRepository.findByTokenAndUsedFalse(req.token())
                .orElseThrow(() -> ApiException.badRequest("Invalid or already used reset token"));
        if (prt.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw ApiException.badRequest("Reset token has expired");
        }
        User user = prt.getUser();
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);
        prt.setUsed(true);
        passwordResetTokenRepository.save(prt);
        auditService.logActivity(user.getEmail(), "PASSWORD_RESET", "User", user.getId().toString(), "Password updated via reset token");
        return Map.of("message", "Password has been reset successfully.");
    }

    private AuthResponse issueTokenPair(User user) {
        List<String> roles = user.getRoles().stream().map(Role::getName).sorted().toList();
        String accessToken = jwtService.generateAccessToken(user.getEmail(), Map.of(
                "uid", user.getId().toString(),
                "roles", roles
        ));
        String rawRefresh = UUID.randomUUID() + "." + UUID.randomUUID();
        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setTokenHash(jwtService.sha256(rawRefresh));
        rt.setExpiresAt(LocalDateTime.now().plusSeconds(jwtService.getRefreshExpirationMs() / 1000));
        refreshTokenRepository.save(rt);

        return new AuthResponse(accessToken, rawRefresh, user.getId(), user.getFullName(), user.getEmail(), roles);
    }
}
