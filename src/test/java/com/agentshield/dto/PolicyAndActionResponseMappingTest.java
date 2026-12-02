package com.agentshield.dto;

import com.agentshield.dto.response.ActionRequestResponse;
import com.agentshield.dto.response.PolicyResponse;
import com.agentshield.entity.ActionRequest;
import com.agentshield.entity.Agent;
import com.agentshield.entity.PermissionPolicy;
import com.agentshield.enums.ActionType;
import com.agentshield.enums.AgentStatus;
import com.agentshield.enums.PermissionDecision;
import com.agentshield.enums.RequestStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PolicyAndActionResponseMappingTest {

    private final Agent agent = Agent.builder()
            .id(UUID.randomUUID())
            .name("Report bot")
            .status(AgentStatus.ACTIVE)
            .build();

    @Test
    @DisplayName("PolicyResponse copies policy fields and the agent id")
    void policyResponseMapsFields() {
        PermissionPolicy policy = PermissionPolicy.builder()
                .id(UUID.randomUUID())
                .agent(agent)
                .actionType(ActionType.DELETE_FILE)
                .decision(PermissionDecision.REQUIRE_APPROVAL)
                .createdAt(LocalDateTime.of(2026, 3, 1, 9, 0))
                .updatedAt(LocalDateTime.of(2026, 3, 2, 9, 0))
                .build();

        PolicyResponse response = PolicyResponse.fromEntity(policy);

        assertEquals(policy.getId(), response.getId());
        assertEquals(agent.getId(), response.getAgentId());
        assertEquals(ActionType.DELETE_FILE, response.getActionType());
        assertEquals(PermissionDecision.REQUIRE_APPROVAL, response.getDecision());
        assertEquals(policy.getCreatedAt(), response.getCreatedAt());
        assertEquals(policy.getUpdatedAt(), response.getUpdatedAt());
    }

    private ActionRequest actionRequest() {
        return ActionRequest.builder()
                .id(UUID.randomUUID())
                .agent(agent)
                .actionType(ActionType.SEND_EMAIL)
                .description("Weekly report")
                .parameters(Map.of("to", "team@example.com"))
                .decision(PermissionDecision.REQUIRE_APPROVAL)
                .status(RequestStatus.PENDING_APPROVAL)
                .idempotencyKey("key-1")
                .createdAt(LocalDateTime.of(2026, 4, 1, 10, 0))
                .expiresAt(LocalDateTime.of(2026, 4, 2, 10, 0))
                .build();
    }

    @Test
    @DisplayName("ActionRequestResponse copies request and agent fields")
    void actionResponseMapsFields() {
        ActionRequest request = actionRequest();

        ActionRequestResponse response = ActionRequestResponse.fromEntity(request);

        assertEquals(request.getId(), response.getId());
        assertEquals(agent.getId(), response.getAgentId());
        assertEquals("Report bot", response.getAgentName());
        assertEquals(ActionType.SEND_EMAIL, response.getActionType());
        assertEquals("Weekly report", response.getDescription());
        assertEquals(Map.of("to", "team@example.com"), response.getParameters());
        assertEquals(PermissionDecision.REQUIRE_APPROVAL, response.getDecision());
        assertEquals(RequestStatus.PENDING_APPROVAL, response.getStatus());
        assertEquals("key-1", response.getIdempotencyKey());
        assertEquals(request.getCreatedAt(), response.getCreatedAt());
        assertEquals(request.getExpiresAt(), response.getExpiresAt());
        assertNull(response.getExecutionResult());
    }

    @Test
    @DisplayName("ActionRequestResponse includes the execution result when given")
    void actionResponseCarriesExecutionResult() {
        ActionRequestResponse response = ActionRequestResponse.fromEntity(actionRequest(), "SIMULATED: done");

        assertEquals("SIMULATED: done", response.getExecutionResult());
    }
}
