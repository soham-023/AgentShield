package com.agentshield.controller;

import com.agentshield.dto.request.CreateAgentRequest;
import com.agentshield.dto.request.UpdateAgentRequest;
import com.agentshield.dto.response.AgentResponse;
import com.agentshield.dto.response.CreateAgentResponse;
import com.agentshield.service.AgentService;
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
 * Lets a signed-in user register, view, update and delete their AI agents and
 * rotate an agent's API key. The raw key is returned only when it is issued.
 */
@RestController
@RequestMapping("/api/v1/agents")
@RequiredArgsConstructor
@Tag(name = "Agent Management", description = "Endpoints for registering, viewing, modifying, and rotating keys for AI agents")
public class AgentController {

    private final AgentService agentService;

    /**
     * Registers a new agent for the signed-in user.
     *
     * @param request the agent's name and optional description
     * @return {@code 201 Created} with the agent and its raw API key, shown only this once
     */
    @PostMapping
    @Operation(summary = "Register a new AI agent", description = "Creates a new agent and returns the plain API key once. The raw key cannot be retrieved again.")
    public ResponseEntity<CreateAgentResponse> createAgent(@Valid @RequestBody CreateAgentRequest request) {
        CreateAgentResponse response = agentService.createAgent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Lists the caller's agents, or every agent when the caller is an {@code ADMIN}.
     *
     * @return {@code 200 OK} with the agents; API key hashes are never included
     */
    @GetMapping
    @Operation(summary = "List all agents", description = "Returns all agents owned by the calling user, or all system agents for ADMIN")
    public ResponseEntity<List<AgentResponse>> getAllAgents() {
        List<AgentResponse> agents = agentService.getAllAgents();
        return ResponseEntity.ok(agents);
    }

    /**
     * Returns one agent the caller owns.
     *
     * @param agentId the agent's id
     * @return {@code 200 OK} with the agent; {@code 404} if it does not exist, {@code 403} if it is not the caller's
     */
    @GetMapping("/{agentId}")
    @Operation(summary = "Get agent by ID", description = "Retrieves details of a specific agent by its UUID")
    public ResponseEntity<AgentResponse> getAgentById(@PathVariable UUID agentId) {
        AgentResponse response = agentService.getAgentById(agentId);
        return ResponseEntity.ok(response);
    }

    /**
     * Replaces an agent's name, description and status.
     *
     * @param agentId the agent's id
     * @param request the new values; set status to {@code DISABLED} to block the agent
     * @return {@code 200 OK} with the updated agent
     */
    @PutMapping("/{agentId}")
    @Operation(summary = "Update an agent", description = "Updates an agent's name, description, or active/disabled status")
    public ResponseEntity<AgentResponse> updateAgent(
            @PathVariable UUID agentId,
            @Valid @RequestBody UpdateAgentRequest request) {
        AgentResponse response = agentService.updateAgent(agentId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes an agent together with its policies and action requests.
     *
     * @param agentId the agent's id
     * @return {@code 204 No Content}
     */
    @DeleteMapping("/{agentId}")
    @Operation(summary = "Delete an agent", description = "Deletes an agent and cascades to its policies and requests")
    public ResponseEntity<Void> deleteAgent(@PathVariable UUID agentId) {
        agentService.deleteAgent(agentId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Issues a new API key for an agent; the previous key stops working at once.
     *
     * @param agentId the agent's id
     * @return {@code 200 OK} with the new raw API key, shown only this once
     */
    @PostMapping("/{agentId}/rotate-api-key")
    @Operation(summary = "Rotate agent API key", description = "Invalidates the previous API key and generates a new one. The new key is returned once.")
    public ResponseEntity<CreateAgentResponse> rotateApiKey(@PathVariable UUID agentId) {
        CreateAgentResponse response = agentService.rotateApiKey(agentId);
        return ResponseEntity.ok(response);
    }
}
