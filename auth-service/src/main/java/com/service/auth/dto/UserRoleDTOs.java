package com.service.auth.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class UserRoleDTOs {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssignRequest {
        @NotNull(message = "User ID is required")
        private UUID userId;
        
        @NotNull(message = "Role ID is required")
        private UUID roleId;
        
        @NotNull(message = "Application ID is required")
        private UUID applicationId;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID id;
        private UUID userId;
        private UUID roleId;
        private String roleName;
        private UUID applicationId;
        private String applicationName;
    }
}
