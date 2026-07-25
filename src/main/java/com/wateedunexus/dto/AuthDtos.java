package com.wateedunexus.dto;

import com.wateedunexus.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class AuthDtos {

    // "email" here is the login identifier — it may be an email address or a plain username.
    public record LoginRequest(
            @NotBlank String email,
            @NotBlank String password) {
    }

    public record RegisterRequest(
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank String password,
            Role role) {
    }

    public record AuthResponse(
            String token,
            Long userId,
            String fullName,
            String email,
            String role,
            List<String> permissions,
            Long schoolId,
            String schoolName,
            String schoolCode,
            List<GrantedSchool> grantedSchools) {
    }

    /** A school a non-SUPERADMIN user has been granted access to, beyond their own home school —
        enough to render a switcher option (see UserController#setGrantedSchools). */
    public record GrantedSchool(Long id, String name, String code) {
    }
}
