package com.agentshield.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

class ApprovalExpiredExceptionTest {

    @Test
    @DisplayName("ApprovalExpiredException is a BadRequestException")
    void isBadRequest() {
        assertInstanceOf(BadRequestException.class, new ApprovalExpiredException("expired"));
    }

    @Test
    @DisplayName("ApprovalExpiredException is reported as 400 with its message")
    void handledAsBadRequest() {
        var request = new MockHttpServletRequest("POST", "/api/v1/approvals/abc/approve");

        ResponseEntity<ErrorResponse> response = new GlobalExceptionHandler()
                .handleBadRequest(new ApprovalExpiredException("Approval window has expired"), request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Approval window has expired", response.getBody().getMessage());
        assertEquals("/api/v1/approvals/abc/approve", response.getBody().getPath());
    }
}
