package group.digitalspeak.taskly.dto.response;

import java.util.Map;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.enums.FieldTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CustomFieldResp extends BaseDto {
	private String name;
	private FieldTypeEnum type;
	private Map<String, Object> settings;
	private UUID spaceId; // Changed from SpaceResp to UUID spaceId
}