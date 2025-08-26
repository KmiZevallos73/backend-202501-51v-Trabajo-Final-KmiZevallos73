package com.kmi.tenis.tenisbackend.repo;

import com.kmi.tenis.tenisbackend.domain.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
