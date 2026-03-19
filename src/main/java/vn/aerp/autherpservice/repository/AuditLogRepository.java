package vn.aerp.autherpservice.repository;

import vn.aerp.autherpservice.model.AuthAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuthAuditLog, Long> {
    Page<AuthAuditLog> findByUserId(Long userId, Pageable pageable);

    List<AuthAuditLog> findByUsername(String username);

    Page<AuthAuditLog> findByAction(String action, Pageable pageable);

    Page<AuthAuditLog> findByStatus(String status, Pageable pageable);
}

