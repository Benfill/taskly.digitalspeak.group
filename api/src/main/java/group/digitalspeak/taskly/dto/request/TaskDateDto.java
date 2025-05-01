package group.digitalspeak.taskly.dto.request;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class TaskDateDto {
	private LocalDateTime start;
	private LocalDateTime end;
}
