package group.digitalspeak.taskly.dto.auth;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthRequestDTO {
    @NotBlank
    private String email;
    
    @NotBlank
    private String password;
    
    private UUID applicationId;
} 