package vn.aerp.autherpservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.aerp.autherpservice.model.AuthAuditLog;
import vn.aerp.autherpservice.repository.AuditLogRepository;

import java.util.List;

@Service
@Slf4j
public class AuditService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    public AuthAuditLog logAuthAction(Long userId, String username, String action, String status, 
                                      String ipAddress, String userAgent, String details) {
        AuthAuditLog auditLog = AuthAuditLog.builder()
                .userId(userId)
                .username(username)
                .action(action)
                .status(status)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .details(details)
                .build();

        return auditLogRepository.save(auditLog);
    }

    public Page<AuthAuditLog> getAuditLogsByUserId(Long userId, Pageable pageable) {
        return auditLogRepository.findByUserId(userId, pageable);
    }

    public List<AuthAuditLog> getAuditLogsByUsername(String username) {
        return auditLogRepository.findByUsername(username);
    }

    public Page<AuthAuditLog> getAuditLogsByAction(String action, Pageable pageable) {
        return auditLogRepository.findByAction(action, pageable);
    }

    public Page<AuthAuditLog> getAuditLogsByStatus(String status, Pageable pageable) {
        return auditLogRepository.findByStatus(status, pageable);
    }
}

