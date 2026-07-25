package com.wateedunexus.config;

import com.wateedunexus.security.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authorization.AuthorityAuthorizationManager;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.authorization.AuthorizationManagers;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.StaticHeadersWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Content-Security-Policy. The frontend relies on inline &lt;script&gt; blocks and
     * inline event handlers, so 'unsafe-inline' is required for script/style — but
     * everything else is locked down: no plugins (object-src 'none'), no &lt;base&gt;
     * hijack (base-uri 'self'), no clickjacking (frame-ancestors 'none'), and — most
     * importantly — connect-src 'self' so an injected script can't exfiltrate data to
     * an attacker-controlled server. Google Fonts + the embedded Maps iframe are the
     * only external origins allowed.
     */
    private static final String CONTENT_SECURITY_POLICY = String.join("; ",
            "default-src 'self'",
            "base-uri 'self'",
            "object-src 'none'",
            "frame-ancestors 'none'",
            "form-action 'self'",
            "script-src 'self' 'unsafe-inline'",
            "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com",
            "font-src 'self' https://fonts.gstatic.com",
            "img-src 'self' data: https:",
            "connect-src 'self'",
            "frame-src https://www.google.com",
            "upgrade-insecure-requests");

    private final JwtAuthFilter jwtAuthFilter;

    @Value("${app.cors.allowed-origins:}")
    private String allowedOrigins;

    // ---- Authorization helpers: role checks + SUPERADMIN-granted capability (PERM_*) checks ----
    private static AuthorizationManager<RequestAuthorizationContext> anyRole(String... roles) {
        return AuthorityAuthorizationManager.hasAnyRole(roles);
    }
    private static AuthorizationManager<RequestAuthorizationContext> role(String r) {
        return AuthorityAuthorizationManager.hasRole(r);
    }
    private static AuthorizationManager<RequestAuthorizationContext> perm(String... authorities) {
        return AuthorityAuthorizationManager.hasAnyAuthority(authorities);
    }
    /** Allow if ANY of the given managers grants access (role OR granted capability). */
    @SafeVarargs
    private static AuthorizationManager<RequestAuthorizationContext> either(
            AuthorizationManager<RequestAuthorizationContext>... managers) {
        return AuthorizationManagers.anyOf(managers);
    }

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // ---- Security response headers (defense-in-depth) ----
            .headers(headers -> headers
                // Clickjacking protection (CSP frame-ancestors covers modern browsers; this covers old ones).
                .frameOptions(fo -> fo.deny())
                .contentSecurityPolicy(csp -> csp.policyDirectives(CONTENT_SECURITY_POLICY))
                .referrerPolicy(rp -> rp.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                // Only honoured over HTTPS; harmless over plain HTTP. Two years, incl. subdomains.
                .httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).maxAgeInSeconds(63072000))
                // Drop powerful browser features the app never uses.
                .addHeaderWriter(new StaticHeadersWriter("Permissions-Policy",
                        "camera=(), microphone=(), geolocation=(), payment=(), usb=(), browsing-topics=()")))
            .authorizeHttpRequests(auth -> auth
                // static frontend
                .requestMatchers(
                        "/", "/index.html", "/login.html", "/dashboard.html",
                        "/report-card.html", "/class-report.html", "/id-card.html", "/invoice.html", "/expense-voucher.html",
                        "/finance-report.html", "/audit-log.html",
                        "/css/**", "/js/**", "/assets/**", "/favicon.ico"
                ).permitAll()
                // allow the error dispatch so real status codes + messages surface (not turned into 403)
                .requestMatchers("/error").permitAll()
                // Logout just records an audit event attributed to the caller, so (unlike
                // login) it needs a real identity — declared before the broad /api/auth/**
                // permitAll rule below so it isn't shadowed by it.
                .requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()
                // public API: auth. Public contact-form/chat submissions go through
                // /api/public/messages now (it can target a specific school or EEduNexus
                // itself); POST /api/messages and /api/appointments are staff-only below.
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                // ID-card QR image: encodes only an in-app URL (no record data) and is loaded
                // via <img>, which can't send the JWT header — so it must be public.
                .requestMatchers(HttpMethod.GET, "/api/qr").permitAll()

                // Own-school branding (name/logo/contact) for rendering documents — any
                // authenticated role, not just SUPERADMIN. Declared before the SUPERADMIN-only
                // rule below so it isn't shadowed by it.
                .requestMatchers(HttpMethod.GET, "/api/schools/current").authenticated()
                // School (tenant) administration — creating/editing schools — is SUPERADMIN only.
                // (Also enforced by @PreAuthorize on SchoolController.)
                .requestMatchers("/api/schools/**").hasRole("SUPERADMIN")

                // Login/logout audit trail — SUPERADMIN only. (Also enforced by @PreAuthorize
                // on AuditController.)
                .requestMatchers("/api/audit/**").hasRole("SUPERADMIN")

                // Inquiries directed at EEduNexus itself (not a school) — SUPERADMIN only.
                // (Also enforced by @PreAuthorize on PlatformInquiryController.)
                .requestMatchers("/api/platform-inquiries/**").hasRole("SUPERADMIN")

                // Whole-database or per-school backup/restore/delete — SUPERADMIN only. (Also
                // enforced by @PreAuthorize on BackupController.)
                .requestMatchers("/api/backups/**").hasRole("SUPERADMIN")

                // Recurring backup/restore schedules — SUPERADMIN only. (Also enforced by
                // @PreAuthorize on BackupScheduleController.)
                .requestMatchers("/api/backup-schedules/**").hasRole("SUPERADMIN")

                // Fee Schedule (Registration/Term 1/2/3/other fee lines): SUPERADMIN manages it;
                // school staff, students & parents may read it, same audience as /api/fees/** GET.
                .requestMatchers(HttpMethod.GET, "/api/fee-schedule/**")
                    .hasAnyRole("ADMIN", "MANAGER", "STUDENT", "PARENT")
                .requestMatchers("/api/fee-schedule/**").hasRole("SUPERADMIN")

                // Academic Calendar (term periods, holidays): SUPERADMIN manages it; every
                // authenticated role may read the dates.
                .requestMatchers(HttpMethod.GET, "/api/academic-terms/**", "/api/holidays/**").authenticated()
                .requestMatchers("/api/academic-terms/**", "/api/holidays/**").hasRole("SUPERADMIN")

                // Public marketing-site logo — SUPERADMIN-only to edit; publicly readable via
                // /api/public/content instead.
                .requestMatchers("/api/landing-content/**").hasRole("SUPERADMIN")

                // Public marketing-site media gallery (pictures, uploaded/linked videos) —
                // SUPERADMIN-only to edit; publicly readable via /api/public/media instead.
                .requestMatchers("/api/landing-media/**").hasRole("SUPERADMIN")

                // Every other text block/photo override on the public site + login page —
                // SUPERADMIN-only to edit; publicly readable via /api/public/page-content instead.
                .requestMatchers("/api/page-content/**").hasRole("SUPERADMIN")

                // Account administration is strictly ADMIN/SUPERADMIN. Declared BEFORE the
                // capability rules below so a SUPERADMIN-granted PERM_* can NEVER create,
                // modify or delete user accounts. (Also enforced by @PreAuthorize on UserController.)
                .requestMatchers("/api/users/**").hasRole("ADMIN")

                // Recycle bin (view / restore / purge soft-deleted records) is SUPERADMIN-only.
                // Declared before the DELETE rule so a granted PERM_DELETE can't purge from trash.
                .requestMatchers("/api/trash/**").hasRole("SUPERADMIN")

                // Deleting any (non-user) record: ADMIN, or a user granted the Delete capability.
                .requestMatchers(HttpMethod.DELETE, "/api/**").access(either(role("ADMIN"), perm("PERM_DELETE")))

                // Classes / Subjects: reading is also needed by TEACHER for the gradebook and the
                // class/subject picker dropdowns (students, grades, attendance forms).
                .requestMatchers(HttpMethod.GET, "/api/classes/**", "/api/subjects/**")
                    .access(either(anyRole("ADMIN", "MANAGER", "TEACHER"), perm("PERM_READ")))
                // Classes / Subjects / Expenses (create/update): ADMIN/MANAGER, or a granted capability.
                .requestMatchers("/api/classes/**", "/api/subjects/**", "/api/expenses/**")
                    .access(either(anyRole("ADMIN", "MANAGER"), perm("PERM_CREATE", "PERM_EDIT")))

                // Teachers / Personnel: managed by ADMIN/MANAGER (or a granted capability); read-only
                // access is also needed by TEACHER/PERSONNEL for the ID-card "select person" dropdown.
                .requestMatchers(HttpMethod.POST, "/api/teachers/**", "/api/personnel/**")
                    .access(either(anyRole("ADMIN", "MANAGER"), perm("PERM_CREATE")))
                .requestMatchers(HttpMethod.PUT, "/api/teachers/**", "/api/personnel/**")
                    .access(either(anyRole("ADMIN", "MANAGER"), perm("PERM_EDIT")))
                .requestMatchers(HttpMethod.GET, "/api/teachers/**", "/api/personnel/**")
                    .access(either(anyRole("ADMIN", "MANAGER", "TEACHER", "PERSONNEL"), perm("PERM_READ")))

                // Overview stats: school-wide aggregates (fees billed/collected, attendance rate,
                // headcounts) — MANAGER/ADMIN/SUPERADMIN only, deliberately with no PERM_READ
                // fallback (unlike every other rule below): TEACHER/PERSONNEL/STUDENT/PARENT must
                // never see this even via a granted capability, since it reveals school-wide
                // financials beyond what a student/parent's own fee view shows.
                .requestMatchers(HttpMethod.GET, "/api/stats/**").hasAnyRole("MANAGER", "ADMIN", "SUPERADMIN")

                // Parents / gradebook / attendance: staff + teachers manage these (or a granted capability).
                .requestMatchers("/api/parents/**", "/api/grades/**", "/api/attendance/**")
                    .access(either(anyRole("ADMIN", "MANAGER", "TEACHER"), perm("PERM_CREATE", "PERM_EDIT", "PERM_READ")))

                // Students: staff/teachers manage (or a granted capability); PERSONNEL gets read-only
                // (ID-card dropdown); students & parents may only read (ownership scoped in-controller).
                .requestMatchers(HttpMethod.POST, "/api/students/**")
                    .access(either(anyRole("ADMIN", "MANAGER", "TEACHER"), perm("PERM_CREATE")))
                .requestMatchers(HttpMethod.PUT, "/api/students/**")
                    .access(either(anyRole("ADMIN", "MANAGER", "TEACHER"), perm("PERM_EDIT")))
                .requestMatchers(HttpMethod.GET, "/api/students/**")
                    .access(either(anyRole("ADMIN", "MANAGER", "TEACHER", "PERSONNEL", "STUDENT", "PARENT"), perm("PERM_READ")))

                // Fees: staff record invoices/payments (or a granted capability); students/parents read only.
                .requestMatchers(HttpMethod.POST, "/api/fees/**")
                    .access(either(anyRole("ADMIN", "MANAGER"), perm("PERM_CREATE")))
                .requestMatchers(HttpMethod.PUT, "/api/fees/**")
                    .access(either(anyRole("ADMIN", "MANAGER"), perm("PERM_EDIT")))
                .requestMatchers(HttpMethod.GET, "/api/fees/**")
                    .access(either(anyRole("ADMIN", "MANAGER", "STUDENT", "PARENT"), perm("PERM_READ")))

                // Class-wide report (all pupils + class averages): staff only, no student/parent access.
                // A granted PERM_READ still only unlocks staff-shaped views like this one — never
                // Overview (see /api/stats/** below, deliberately excluded from every PERM_* grant).
                .requestMatchers(HttpMethod.GET, "/api/report-cards/class")
                    .access(either(anyRole("ADMIN", "MANAGER", "TEACHER"), perm("PERM_READ")))

                // Report cards: read-only, ownership scoped in-controller
                .requestMatchers(HttpMethod.GET, "/api/report-cards/**")
                    .access(either(anyRole("ADMIN", "MANAGER", "TEACHER", "STUDENT", "PARENT"), perm("PERM_READ")))

                // Customer-service inbox: staff only beyond the public POST above
                .requestMatchers("/api/messages/**", "/api/appointments/**").hasAnyRole("ADMIN", "MANAGER", "PERSONNEL")

                // Internal chat: any authenticated role (staff, teacher, student, parent) — access
                // is scoped to the caller's own conversations inside ChatController itself, not by
                // role, so no role list belongs here.
                .requestMatchers("/api/chat/**").authenticated()

                // Announcements: everyone authenticated can read; staff (or a granted capability) publish/edit
                .requestMatchers(HttpMethod.GET, "/api/announcements/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/announcements/**")
                    .access(either(anyRole("ADMIN", "MANAGER"), perm("PERM_CREATE")))
                .requestMatchers(HttpMethod.PUT, "/api/announcements/**")
                    .access(either(anyRole("ADMIN", "MANAGER"), perm("PERM_EDIT")))

                // everything else requires a valid token
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * The frontend is served from the same origin as the API, so cross-origin requests
     * aren't needed by default (empty allow-list = no cross-origin browser access).
     * Set app.cors.allowed-origins (comma-separated) only if the frontend is ever hosted
     * on a different origin than this API.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        List<String> origins = allowedOrigins == null || allowedOrigins.isBlank()
                ? List.of()
                : Arrays.stream(allowedOrigins.split(",")).map(String::trim).toList();
        config.setAllowedOrigins(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
