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
import group.digitalspeak.taskly.service.impl.AuthClientServiceImpl;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final AuthClientServiceImpl authClientService;
    
    @Autowired
    public AuthController(AuthClientServiceImpl authClientService) {
        this.authClientService = authClientService;
    }
    
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        AuthResponseDTO response = authClientService.login(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
        UserResponseDTO response = authClientService.register(request);
        return ResponseEntity.ok(response);
    }
} 