package com.agentshield.dto;

import com.agentshield.dto.response.AgentResponse;
import com.agentshield.dto.response.CreateAgentResponse;
import com.agentshield.entity.Agent;
import com.agentshield.entity.User;
import com.agentshield.enums.AgentStatus;

import com.agentshield.enums.UserRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AgentResponseMappingTest {

    private final User owner = User.builder()
    
            .id(UUID.randomUUID())
            .name("Owner")
            .email("owner@example.com")
            .role(UserRole.USER)
            .build();

    private Agent agent(User agentOwner) {
        return Agent.builder()
                .id(UUID.randomUUID())
                .name("Mail bot")
            
                .description("Reads the inbox")
                .owner(agentOwner)
                .apiKeyHash("hash-should-never-leak")
                .status(AgentStatus.ACTIVE)
                .createdAt(LocalDateTime.of(2026, 1, 2, 3, 4))
                .build();
    }

    @Test
    @DisplayName("AgentResponse copies agent and owner fields")
    
    void agentResponseMapsFields() {
        Agent agent = agent(owner);

        AgentResponse response = AgentResponse.fromEntity(agent);

        assertEquals(agent.getId(), response.getId());
        assertEquals("Mail bot", response.getName());
        assertEquals("Reads the inbox", response.getDescription());
        assertEquals(AgentStatus.ACTIVE, response.getStatus());
        assertEquals(owner.getId(), response.getOwnerId());
        assertEquals("owner@example.com", response.getOwnerEmail());
        assertEquals(agent.getCreatedAt(), response.getCreatedAt());
    }

    @Test
    @DisplayName("AgentResponse tolerates an agent without an owner")
    void agentResponseWithoutOwner() {
        
        AgentResponse response = AgentResponse.fromEntity(agent(null));

        assertNull(response.getOwnerId());
        assertNull(response.getOwnerEmail());
    }

    @Test
    @DisplayName("AgentResponse never exposes the API key hash")
    void agentResponseHidesKeyHash() {
        assertFalse(AgentResponse.fromEntity(agent(owner)).toString().contains("hash-should-never-leak"));
    }

    @Test
    @DisplayName("CreateAgentResponse carries the raw key and a warning")
    
    void createAgentResponseCarriesRawKey() {
        Agent agent = agent(owner);

        CreateAgentResponse response = CreateAgentResponse.fromEntity(agent, "as_live_raw");
        

        assertEquals(agent.getId(), response.getId());
        assertEquals("Mail bot", response.getName());
        assertEquals(owner.getId(), response.getOwnerId());
        
        assertEquals("as_live_raw", response.getApiKey());
        assertNotNull(response.getWarning());
        assertFalse(response.toString().contains("hash-should-never-leak"));
    }

    @Test
    @DisplayName("CreateAgentResponse tolerates an agent without an owner")
    void createAgentResponseWithoutOwner() {
        assertNull(CreateAgentResponse.fromEntity(agent(null), "k").getOwnerId());
    }
}
