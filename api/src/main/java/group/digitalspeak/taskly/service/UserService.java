package group.digitalspeak.taskly.service;

import group.digitalspeak.taskly.dto.auth.RegisterRequestDTO;
import group.digitalspeak.taskly.dto.auth.UserResponseDTO;

public interface UserService {
    UserResponseDTO registerUser(RegisterRequestDTO request);
} 