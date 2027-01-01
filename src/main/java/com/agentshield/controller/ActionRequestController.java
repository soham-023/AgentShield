package com.agentshield.controller;

import com.agentshield.dto.request.SubmitActionRequest;
import com.agentshield.dto.response.ActionRequestResponse;
import com.agentshield.security.ApiHeaders;
import com.agentshield.service.ActionRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Endpoints for AI agents to submit actions and for users to review them.
 *
 * <p>{@code POST /api/v1/agent-actions} authenticates with the agent's
 * {@code X-Agent-API-Key} header; the read endpoints need a signed-in user.
 */
@RestController
@Validated
@RequestMapping("/api/v1/agent-actions")
@RequiredArgsConstructor
@Tag(name = "Action Requests", description = "Endpoints for AI agents to submit action requests")
public class ActionRequestController {

    private final ActionRequestService actionRequestService;

    /**
     * Submits an action on behalf of the agent that owns the API key. The
     * agent's policy decides whether it runs now, waits for approval or is
     * rejected.
     *
     * @param apiKey the agent's raw key from the {@code X-Agent-API-Key} header
     * @param request the action type, description, parameters and optional idempotency key
     * @return {@code 200 OK} with the request's decision and status;
     *         {@code 403} if the key is missing or invalid
     */
    @PostMapping
    @Operation(summary = "Submit an action request", description = "AI Agent presents its API key and requests an action (e.g., SEND_EMAIL)")
    public ResponseEntity<ActionRequestResponse> submitAction(
            @RequestHeader(value = ApiHeaders.AGENT_API_KEY, required = false) String apiKey,
            @Valid @RequestBody SubmitActionRequest request) {
        ActionRequestResponse response = actionRequestService.processActionRequest(apiKey, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Returns a page of action requests for the caller's agents.
     *
     * @param page zero-based page index
     * @param size page size, 1 to 100
     * @return {@code 200 OK} with one page of requests
     */
    @GetMapping
    @Operation(summary = "List action requests", description = "View a page of action requests owned by the signed-in user")
    public ResponseEntity<Page<ActionRequestResponse>> getAllRequests(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return ResponseEntity.ok(actionRequestService.getAllRequests(page, size));
    }

    /**
     * Returns one action request belonging to one of the caller's agents.
     *
     * @param requestId the action request's id
     * @return {@code 200 OK} with the request; {@code 404} if not found, {@code 403} if not the caller's
     */
    @GetMapping("/{requestId}")
    @Operation(summary = "Get action request by ID", description = "View details and status of an action request")
    public ResponseEntity<ActionRequestResponse> getRequestById(@PathVariable UUID requestId) {
        return ResponseEntity.ok(actionRequestService.getRequestById(requestId));
    }
}
