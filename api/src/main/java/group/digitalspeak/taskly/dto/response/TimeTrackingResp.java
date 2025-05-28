package group.digitalspeak.taskly.dto.response;

import java.time.LocalDateTime;

import group.digitalspeak.taskly.dto.auth.UserResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TimeTrackingResp extends BaseDto {
	private LocalDateTime startTime;
	private LocalDateTime endTime;
	private Long duration;
	private UserResponseDTO user;
}