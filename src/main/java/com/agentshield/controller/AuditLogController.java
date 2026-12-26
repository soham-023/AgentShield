package com.agentshield.controller;

import com.agentshield.entity.AuditLog;
import com.agentshield.repository.AuditLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Read-only access to the audit trail, newest entries first, paged with
 * {@code page} (default 0) and {@code size} (default 50).
 */
@RestController
@Validated
@RequestMapping("/api/v1/audit-logs")
    
@RequiredArgsConstructor
@Tag(name = "Audit Logs", description = "Endpoints for viewing the immutable security audit history")
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;

    /**
     * Returns a page of audit events, newest first.
     *
     * @param page zero-based page index
     * @param size page size, 1 to 100
     * @return {@code 200 OK} with one page of audit events
     */
    @GetMapping
    @Operation(summary = "List audit logs", description = "Returns chronological immutable audit events with pagination")
    public ResponseEntity<Page<AuditLog>> getAuditLogs(
        
            @RequestParam(defaultValue = "0") @Min(0) int page,
        
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        Page<AuditLog> logs = auditLogRepository.findAll(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return ResponseEntity.ok(logs);
    }
}
