package com.wateedunexus.controller;

import com.wateedunexus.dto.AuthDtos.*;
import com.wateedunexus.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Self-registration is disabled — accounts are created by an administrator only.
    // (Sign-in is the only public auth operation.)

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    /**
     * Records a LOGOUT audit event. JWTs are stateless — this doesn't invalidate the token
     * (the client discards it locally) — it exists purely so the audit trail knows when a
     * session ended, not just when it began. Requires authentication (see SecurityConfig) so
     * the event can be attributed to a real user.
     */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(Authentication auth) {
        if (auth != null) {
            authService.logout(auth.getName());
        }
    }
}
