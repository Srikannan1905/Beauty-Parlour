package com.example.beauty.repository;

import com.example.beauty.model.AuditLog;
import com.example.beauty.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    List<AuditLog> findByUser(User user);
    
    List<AuditLog> findByAction(String action);
    
    List<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId);
    
    Page<AuditLog> findByTimestampBetween(OffsetDateTime start, OffsetDateTime end, Pageable pageable);
    
    Page<AuditLog> findByUser(User user, Pageable pageable);
}
