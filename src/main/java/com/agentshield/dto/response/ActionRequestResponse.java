package com.agentshield.dto.response;

import com.agentshield.entity.ActionRequest;
import com.agentshield.enums.ActionType;
import com.agentshield.enums.PermissionDecision;
import com.agentshield.enums.RequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * An action request as returned by the API: the policy decision, current
 * status, approval expiry (for pending requests) and, once the action has run,
 * the simulated execution result.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActionRequestResponse {

    private UUID id;
    private UUID agentId;
    private String agentName;
    private ActionType actionType;
    private String description;
    private Map<String, Object> parameters;
    private PermissionDecision decision;
    private RequestStatus status;
    private String idempotencyKey;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private String executionResult;

    /**
     * Maps an action request without an execution result.
     *
     * @param request the entity; its agent must be loaded
     * @return the response with {@code executionResult} left null
     */
    public static ActionRequestResponse fromEntity(ActionRequest request) {
        return fromEntity(request, null);
    }

    /**
     * Maps an action request together with the result of running it.
     *
     * @param request the entity; its agent must be loaded
     * @param executionResult the simulated execution output, or null if it has not run
     * @return the response
     */
    public static ActionRequestResponse fromEntity(ActionRequest request, String executionResult) {
        return ActionRequestResponse.builder()
                .id(request.getId())
                .agentId(request.getAgent().getId())
                .agentName(request.getAgent().getName())
                .actionType(request.getActionType())
                .description(request.getDescription())
                .parameters(request.getParameters())
                .decision(request.getDecision())
                .status(request.getStatus())
                .idempotencyKey(request.getIdempotencyKey())
                .createdAt(request.getCreatedAt())
                .expiresAt(request.getExpiresAt())
                .executionResult(executionResult)
                .build();
    }
}
