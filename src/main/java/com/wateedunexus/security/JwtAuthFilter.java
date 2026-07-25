package com.wateedunexus.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Authenticates the request from its JWT, then resolves the tenant (school) it runs as into
 * {@link TenantContext} for the rest of the request: a SUPERADMIN has no fixed school, so they
 * pick one per request via the X-School-Id header (e.g. from a school switcher in the UI); every
 * other role always has a home school baked into their own token, but a user a SUPERADMIN has
 * granted extra schools to (see UserController#setGrantedSchools) can ALSO switch via that same
 * header — restricted to their home school plus whatever's in the token's grantedSchoolIds
 * claim, both baked in at login time. A header value outside that set is silently ignored
 * (falls back to the home school) rather than rejected, so a stale/mistaken header never turns
 * into a hard failure.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthFilter(JwtService jwtService, CustomUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        try {
            String header = request.getHeader("Authorization");
            if (header != null && header.startsWith("Bearer ")) {
                String token = header.substring(7);
                try {
                    Claims claims = jwtService.parse(token);
                    String email = claims.getSubject();
                    if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
                        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());
                        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(auth);

                        resolveTenant(request, claims);
                    }
                } catch (JwtException | IllegalArgumentException ex) {
                    // invalid token -> leave unauthenticated
                    SecurityContextHolder.clearContext();
                }
            }
            filterChain.doFilter(request, response);
        } finally {
            // This thread returns to the servlet container's pool afterwards — never let one
            // caller's tenant leak into the next request served by the same pooled thread.
            TenantContext.clear();
        }
    }

    private void resolveTenant(HttpServletRequest request, Claims claims) {
        if ("SUPERADMIN".equals(claims.get("role", String.class))) {
            String headerSchool = request.getHeader("X-School-Id");
            if (headerSchool != null && !headerSchool.isBlank()) {
                try {
                    TenantContext.set(Long.parseLong(headerSchool.trim()));
                } catch (NumberFormatException ignored) {
                    // leave unset -> resolver falls back to its "no tenant" sentinel
                }
            }
            return;
        }

        Long homeSchoolId = null;
        Object rawHome = claims.get("schoolId");
        if (rawHome instanceof Number n) homeSchoolId = n.longValue();

        String headerSchool = request.getHeader("X-School-Id");
        if (headerSchool != null && !headerSchool.isBlank()) {
            try {
                long requested = Long.parseLong(headerSchool.trim());
                if (requested == (homeSchoolId == null ? Long.MIN_VALUE : homeSchoolId) || grantedSchoolIds(claims).contains(requested)) {
                    TenantContext.set(requested);
                    return;
                }
            } catch (NumberFormatException ignored) {
                // falls through to the home school below
            }
        }
        if (homeSchoolId != null) {
            TenantContext.set(homeSchoolId);
        }
    }

    /** The token's grantedSchoolIds claim (see AuthService#buildResponse), tolerant of whatever
        numeric type the JSON layer deserialized each element as. */
    private Set<Long> grantedSchoolIds(Claims claims) {
        Object raw = claims.get("grantedSchoolIds");
        Set<Long> ids = new HashSet<>();
        if (raw instanceof Collection<?> col) {
            for (Object o : col) {
                if (o instanceof Number n) ids.add(n.longValue());
            }
        }
        return ids;
    }
}
