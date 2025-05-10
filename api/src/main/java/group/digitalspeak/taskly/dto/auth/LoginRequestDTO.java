package group.digitalspeak.taskly.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LoginRequestDTO {
	@NotNull(message = "email is required")
	@NotBlank(message = "email is required")
	private String email;

	@NotNull(message = "email is required")
	@NotBlank(message = "email is required")
	private String password;
}