package com.wateedunexus.service;

import com.wateedunexus.model.AuditAction;
import com.wateedunexus.model.LoginAudit;
import com.wateedunexus.model.User;
import com.wateedunexus.repository.LoginAuditRepository;
import com.wateedunexus.repository.SchoolRepository;
import com.wateedunexus.security.RequestMetadata;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

/** Records login/logout/failed-login events (see LoginAudit) and kicks off best-effort geo-IP enrichment. */
@Service
public class LoginAuditService {

    private final LoginAuditRepository auditRepository;
    private final SchoolRepository schoolRepository;
    private final GeoLocationService geoLocationService;

    public LoginAuditService(LoginAuditRepository auditRepository, SchoolRepository schoolRepository,
                             GeoLocationService geoLocationService) {
        this.auditRepository = auditRepository;
        this.schoolRepository = schoolRepository;
        this.geoLocationService = geoLocationService;
    }

    public void recordSuccess(User user, AuditAction action, HttpServletRequest request) {
        LoginAudit row = new LoginAudit();
        row.setUserId(user.getId());
        row.setUserEmail(user.getEmail());
        row.setUserFullName(user.getFullName());
        row.setRole(user.getRole());
        row.setSchoolId(user.getSchoolId());
        if (user.getSchoolId() != null) {
            schoolRepository.findById(user.getSchoolId()).ifPresent(s -> row.setSchoolName(s.getName()));
        }
        record(row, action, request);
    }

    /** No user id yet at a failed login (wrong password / unknown email) — email is whatever was typed. */
    public void recordFailure(String attemptedEmail, HttpServletRequest request) {
        LoginAudit row = new LoginAudit();
        row.setUserEmail(attemptedEmail == null || attemptedEmail.isBlank() ? "(unknown)" : attemptedEmail);
        record(row, AuditAction.LOGIN_FAILED, request);
    }

    private void record(LoginAudit row, AuditAction action, HttpServletRequest request) {
        String ip = RequestMetadata.clientIp(request);
        String userAgent = request.getHeader("User-Agent");

        row.setAction(action);
        row.setIpAddress(ip);
        row.setUserAgent(userAgent);
        row.setDevice(RequestMetadata.parseDevice(userAgent));
        row = auditRepository.save(row);

        geoLocationService.resolveAndUpdate(row.getId(), ip);
    }
}
