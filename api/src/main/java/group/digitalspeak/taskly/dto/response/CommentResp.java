package group.digitalspeak.taskly.dto.response;

import group.digitalspeak.taskly.dto.auth.UserResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CommentResp extends BaseDto {
	private String content;
	private UserResponseDTO author;
}