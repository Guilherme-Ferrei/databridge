package com.databridge.service;
import com.databridge.domain.AuditLog;
import com.databridge.repository.AuditLogRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
@Service public class AuditService {
    private final AuditLogRepository repository;
    public AuditService(AuditLogRepository repository) { this.repository = repository; }
    public void record(UUID actor, String action, String type, Object resource, String details) {
        var log = new AuditLog(); log.setActorId(actor); log.setAction(action); log.setResourceType(type);
        log.setResourceId(resource == null ? null : resource.toString()); log.setDetails(details == null ? "{}" : details); repository.save(log);
    }
}

