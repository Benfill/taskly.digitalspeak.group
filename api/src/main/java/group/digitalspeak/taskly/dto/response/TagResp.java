package group.digitalspeak.taskly.dto.response;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TagResp extends BaseDto {
	private String name;
	private String color;
	private UUID spaceId; // Changed from SpaceResp to UUID spaceId
}