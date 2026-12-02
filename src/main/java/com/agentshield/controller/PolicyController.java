package com.agentshield.controller;

import com.agentshield.dto.request.CreatePolicyRequest;
import com.agentshield.dto.response.PolicyResponse;
import com.agentshield.service.PolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Manages an agent's permission policies: one {@code ALLOW}, {@code DENY} or
 * {@code REQUIRE_APPROVAL} decision per action type. Action types with no
 * policy are denied by default.
 */
@RestController
@RequestMapping("/api/v1/agents/{agentId}/policies")
@RequiredArgsConstructor
@Tag(name = "Permission Policies", description = "Endpoints for configuring agent permission policies")
public class PolicyController {

    private final PolicyService policyService;

    /**
     * Sets the decision for one action type of an agent, replacing any existing
     * policy for that action type.
     *
     * @param agentId the agent's id; the caller must own it
     * @param request the action type and the decision to apply to it
     * @return {@code 201 Created} with the stored policy, for both new and replaced policies
     */
    @PostMapping
    @Operation(summary = "Set or update policy for an action", description = "Defines whether an action is ALLOW, DENY, or REQUIRE_APPROVAL for this agent")
    public ResponseEntity<PolicyResponse> createOrUpdatePolicy(
            @PathVariable UUID agentId,
            @Valid @RequestBody CreatePolicyRequest request) {
        PolicyResponse response = policyService.createOrUpdatePolicy(agentId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Lists every policy configured for an agent.
     *
     * @param agentId the agent's id; the caller must own it
     * @return {@code 200 OK} with the policies; action types not listed are denied
     */
    @GetMapping
    @Operation(summary = "List all policies for an agent", description = "Retrieves all configured permission rules for this agent")
    public ResponseEntity<List<PolicyResponse>> getPolicies(@PathVariable UUID agentId) {
        return ResponseEntity.ok(policyService.getPoliciesByAgentId(agentId));
    }

    /**
     * Removes one policy, so its action type falls back to default deny.
     *
     * @param agentId the agent's id; the caller must own it
     * @param policyId the policy's id
     * @return {@code 204 No Content}; {@code 404} if the policy does not exist
     */
    @DeleteMapping("/{policyId}")
    @Operation(summary = "Delete a policy", description = "Removes a policy rule (agent will fall back to Default Deny)")
    public ResponseEntity<Void> deletePolicy(
            @PathVariable UUID agentId,
            @PathVariable UUID policyId) {
        policyService.deletePolicy(agentId, policyId);
        return ResponseEntity.noContent().build();
    }
}
