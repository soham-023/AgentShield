package com.agentshield.controller;

import com.agentshield.dto.request.ApprovalDecisionRequest;
import com.agentshield.dto.response.ActionRequestResponse;
import com.agentshield.service.ApprovalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Lets an agent's owner list actions waiting for approval and approve or
 * reject them. Approved actions are executed straight away.
 */
@RestController
@RequestMapping("/api/v1/approvals")
@RequiredArgsConstructor
@Tag(name = "Approval Management", description = "Endpoints for human owners to review and approve/reject pending agent actions")
public class ApprovalController {

    private final ApprovalService approvalService;

    /**
     * Lists action requests waiting for a human decision on the caller's agents.
     *
     * @return {@code 200 OK} with requests in status {@code PENDING_APPROVAL}
     */
    @GetMapping("/pending")
    @Operation(summary = "List pending approvals", description = "Retrieves all action requests currently waiting for human approval")
    public ResponseEntity<List<ActionRequestResponse>> getPendingApprovals() {
        return ResponseEntity.ok(approvalService.getPendingApprovals());
    }

    /**
     * Approves a pending action request and executes it straight away.
     *
     * @param requestId the action request's id
     * @param request optional reviewer comments, up to 500 characters
     * @return {@code 200 OK} with the request and its execution result;
     *         {@code 400} if it is no longer pending or has expired
     */
    @PostMapping("/{requestId}/approve")
    @Operation(summary = "Approve an action request", description = "Authorizes the request and executes the simulated action")
    public ResponseEntity<ActionRequestResponse> approve(
            @PathVariable UUID requestId,
            @Valid @RequestBody(required = false) ApprovalDecisionRequest request) {
        return ResponseEntity.ok(approvalService.approve(requestId, request));
    }

    /**
     * Rejects a pending action request so it is never executed.
     *
     * @param requestId the action request's id
     * @param request optional reviewer comments, up to 500 characters
     * @return {@code 200 OK} with the rejected request;
     *         {@code 400} if it is no longer pending or has expired
     */
    @PostMapping("/{requestId}/reject")
    @Operation(summary = "Reject an action request", description = "Rejects the request and prevents execution")
    public ResponseEntity<ActionRequestResponse> reject(
            @PathVariable UUID requestId,
            @Valid @RequestBody(required = false) ApprovalDecisionRequest request) {
        return ResponseEntity.ok(approvalService.reject(requestId, request));
    }
}
