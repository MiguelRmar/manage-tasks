package com.example.demo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response containing the authentication token")
public class AuthResponse {
    @Schema(description = "JWT access token")
    private String token;

    @Schema(description = "Token type (usually Bearer)", example = "Bearer")
    private String type = "Bearer";

    public AuthResponse(String token) {
        this.token = token;
    }
}
