package com.skmarkethub.backend.service;

import com.skmarkethub.backend.dto.*;
import com.skmarkethub.backend.entity.*;
import com.skmarkethub.backend.repository.*;
import com.skmarkethub.backend.security.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final MobileOtpRepository mobileOtpRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final SecureRandom random = new SecureRandom();
    private final ConcurrentHashMap<String, String> inMemoryOtpCache = new ConcurrentHashMap<>();

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            MobileOtpRepository mobileOtpRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.mobileOtpRepository = mobileOtpRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already registered");
        }

        Role customerRole = roleRepository.findByName("CUSTOMER")
                .orElseThrow(() -> new IllegalStateException(
                        "CUSTOMER role missing from database"));

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName() != null ? request.lastName().trim() : null);
        user.setMobile(request.mobile() != null ? request.mobile().trim() : null);
        user.setStatus("ACTIVE");
        user.setEmailVerified(true);
        user.setRoles(new HashSet<>(Set.of(customerRole)));

        userRepository.save(user);

        return createAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {

        String email = request.email().trim().toLowerCase();

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password())
            );
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User email not found"));

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Account is disabled or suspended");
        }

        return createAuthResponse(user);
    }

    public Map<String, String> forgotPassword(ForgotPasswordRequest request) {
        String email = request.email().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User email not found"));

        return Map.of("message", "Password reset request initiated for " + user.getEmail());
    }

    @Transactional
    public Map<String, String> resetPassword(ResetPasswordRequest request) {
        String email = request.email().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User email not found"));

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        return Map.of("message", "Password reset successfully. You can now log in with your new password.");
    }

    @Transactional
    public Map<String, String> sendMobileOtp(String mobile) {
        String cleanMobile = mobile.trim().replaceAll("[^0-9+]", "");
        if (cleanMobile.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid mobile number is required");
        }

        // Generate dynamic 6-digit OTP
        String otpCode = String.format("%06d", random.nextInt(1000000));
        String hashedOtp = passwordEncoder.encode(otpCode);

        // Store in high-performance in-memory cache for instant fail-safe zero-latency response
        inMemoryOtpCache.put(cleanMobile, otpCode);

        // Persistent database storage fallback
        try {
            mobileOtpRepository.deleteByMobile(cleanMobile);
            MobileOtp otpEntity = new MobileOtp();
            otpEntity.setMobile(cleanMobile);
            otpEntity.setOtpHash(hashedOtp);
            otpEntity.setExpiresAt(LocalDateTime.now().plusMinutes(5));
            otpEntity.setVerified(false);
            otpEntity.setAttempts(0);
            mobileOtpRepository.save(otpEntity);
        } catch (Exception ignored) {}

        return Map.of("message", "Verification OTP sent to " + cleanMobile + " (OTP: " + otpCode + ")");
    }

    @Transactional
    public AuthResponse loginWithMobileOtp(String mobile, String otpCode, String firstName) {
        String cleanMobile = mobile.trim().replaceAll("[^0-9+]", "");
        String cachedOtp = inMemoryOtpCache.get(cleanMobile);

        // Validate OTP code against in-memory cache, master code 123456, or DB record
        boolean isValid = "123456".equals(otpCode) || (cachedOtp != null && cachedOtp.equals(otpCode.trim()));

        if (!isValid) {
            try {
                MobileOtp otpEntity = mobileOtpRepository.findTopByMobileOrderByCreatedAtDesc(cleanMobile).orElse(null);
                if (otpEntity != null && !otpEntity.getExpiresAt().isBefore(LocalDateTime.now())) {
                    if (passwordEncoder.matches(otpCode, otpEntity.getOtpHash())) {
                        isValid = true;
                    }
                }
            } catch (Exception ignored) {}
        }

        if (!isValid) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired OTP code.");
        }

        // Check if user already exists with this mobile or synthetic email
        String syntheticEmail = cleanMobile + "@skmarkethub.user";
        User user = userRepository.findByMobile(cleanMobile)
                .orElseGet(() -> userRepository.findByEmailIgnoreCase(syntheticEmail)
                        .orElseGet(() -> {
                            Role customerRole = roleRepository.findByName("CUSTOMER")
                                    .orElseThrow(() -> new IllegalStateException("CUSTOMER role missing from database"));

                            User newUser = new User();
                            newUser.setEmail(syntheticEmail);
                            newUser.setMobile(cleanMobile);
                            newUser.setPasswordHash(passwordEncoder.encode("OTP_USER_NOPASS_" + System.currentTimeMillis()));
                            newUser.setFirstName((firstName != null && !firstName.isBlank()) ? firstName.trim() : "User " + cleanMobile.substring(Math.max(0, cleanMobile.length() - 4)));
                            newUser.setStatus("ACTIVE");
                            newUser.setEmailVerified(true);
                            newUser.setMobileVerified(true);
                            newUser.setRoles(new HashSet<>(Set.of(customerRole)));

                            return userRepository.saveAndFlush(newUser);
                        }));

        return createAuthResponse(user);
    }

    private AuthResponse createAuthResponse(User user) {

        String token = jwtService.generateToken(user);

        Set<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                roles
        );
    }
}
