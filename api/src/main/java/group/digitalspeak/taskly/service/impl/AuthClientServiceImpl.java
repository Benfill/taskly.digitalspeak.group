package group.digitalspeak.taskly.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import group.digitalspeak.taskly.dto.auth.AuthResponseDTO;
import group.digitalspeak.taskly.dto.auth.RegisterRequestDTO;
import group.digitalspeak.taskly.dto.auth.UserResponseDTO;

@Service
public class AuthClientServiceImpl {

    private final RestTemplate restTemplate;
    
    @Value("${app.auth.service.url:http://localhost:8081}")
    private String authServiceUrl;
    
    @Autowired
    public AuthClientServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    public AuthResponseDTO login(String email, String password) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        String requestBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password);
        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);
        
        return restTemplate.postForObject(authServiceUrl + "/api/auth/login", request, AuthResponseDTO.class);
    }
    
    public UserResponseDTO register(RegisterRequestDTO registerRequest) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<RegisterRequestDTO> request = new HttpEntity<>(registerRequest, headers);
        
        return restTemplate.postForObject(authServiceUrl + "/api/auth/register", request, UserResponseDTO.class);
    }
} 