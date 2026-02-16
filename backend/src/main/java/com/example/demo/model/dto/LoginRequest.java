package com.example.demo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Credentials for user authentication")
public class LoginRequest {
    @Schema(description = "User's unique username", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(description = "User's secret password", example = "admin123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;
}
