package com.wateedunexus.service;

import com.wateedunexus.dto.AuthDtos.*;
import com.wateedunexus.model.AuditAction;
import com.wateedunexus.model.Role;
import com.wateedunexus.model.School;
import com.wateedunexus.model.User;
import com.wateedunexus.repository.SchoolRepository;
import com.wateedunexus.repository.UserRepository;
import com.wateedunexus.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LoginAuditService loginAuditService;
    private final HttpServletRequest request;

    public AuthService(UserRepository userRepository, SchoolRepository schoolRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService,
                       LoginAuditService loginAuditService, HttpServletRequest request) {
        this.userRepository = userRepository;
        this.schoolRepository = schoolRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.loginAuditService = loginAuditService;
        this.request = request;
    }

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmailIgnoreCase(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }
        User user = new User();
        user.setFullName(req.fullName());
        user.setEmail(req.email());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(req.role() != null ? req.role() : Role.STUDENT);
        userRepository.save(user);
        return buildResponse(user);
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmailIgnoreCase(req.email()).orElse(null);
        if (user == null || !user.isEnabled() || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            loginAuditService.recordFailure(req.email(), request);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }
        loginAuditService.recordSuccess(user, AuditAction.LOGIN, request);
        return buildResponse(user);
    }

    /** Records a LOGOUT audit event for the given (already-authenticated) user's email. */
    public void logout(String email) {
        userRepository.findByEmailIgnoreCase(email)
                .ifPresent(user -> loginAuditService.recordSuccess(user, AuditAction.LOGOUT, request));
    }

    private AuthResponse buildResponse(User user) {
        School school = user.getSchoolId() == null ? null : schoolRepository.findById(user.getSchoolId()).orElse(null);

        List<Long> grantedIds = user.grantedSchoolIdList();
        List<GrantedSchool> grantedSchools = grantedIds.isEmpty() ? List.of()
                : schoolRepository.findAllById(grantedIds).stream()
                    .map(s -> new GrantedSchool(s.getId(), s.getName(), s.getCode()))
                    .toList();

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        claims.put("name", user.getFullName());
        claims.put("uid", user.getId());
        if (user.getSchoolId() != null) claims.put("schoolId", user.getSchoolId());
        // Baked in at login time (not re-checked against the DB on every request) so
        // JwtAuthFilter can validate an X-School-Id switch without a DB round trip; a grant
        // change takes effect the next time the user logs in, same as a role/permission change.
        if (!grantedIds.isEmpty()) claims.put("grantedSchoolIds", grantedIds);
        String token = jwtService.generateToken(user.getEmail(), claims);

        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(),
                user.getRole().name(), user.grantedPermissions(), user.getSchoolId(),
                school == null ? null : school.getName(), school == null ? null : school.getCode(),
                grantedSchools);
    }
}
