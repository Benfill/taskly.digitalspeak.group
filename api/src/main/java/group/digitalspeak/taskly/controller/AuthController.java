package group.digitalspeak.taskly.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import group.digitalspeak.taskly.dto.auth.AuthResponseDTO;
import group.digitalspeak.taskly.dto.auth.LoginRequestDTO;
import group.digitalspeak.taskly.dto.auth.RegisterRequestDTO;
import group.digitalspeak.taskly.dto.auth.UserResponseDTO;
import group.digitalspeak.taskly.service.impl.AuthClientService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	@Autowired
	private AuthClientService authClientService;

	@PostMapping("/login")
	public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request,
			HttpServletResponse resp) {
		AuthResponseDTO response = authClientService.login(request.getEmail(), request.getPassword(), resp);
		return ResponseEntity.ok(response);
	}

	@PostMapping("/register")
	public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
		UserResponseDTO response = authClientService.register(request);
		return ResponseEntity.ok(response);
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(HttpServletResponse response) {
		// Clear the JWT cookie
		Cookie cookie = new Cookie("jwt", null);
		cookie.setHttpOnly(true);
		cookie.setSecure(true);
		cookie.setPath("/");
		cookie.setMaxAge(0); // Immediately expire
		response.addCookie(cookie);

		return ResponseEntity.ok().build();
	}
}