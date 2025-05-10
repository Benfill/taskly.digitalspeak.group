package group.digitalspeak.taskly.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestDTO {
	@NotNull(message = "email is required")
	@NotBlank(message = "email is required")
	private String email;

	@NotNull(message = "password is required")
	@NotBlank(message = "password is required")
	private String password;

	@NotNull(message = "first name is required")
	@NotBlank(message = "first name is required")
	private String firstName;
	private String lastName;
}