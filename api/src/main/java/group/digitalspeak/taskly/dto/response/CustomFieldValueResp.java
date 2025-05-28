package group.digitalspeak.taskly.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CustomFieldValueResp extends BaseDto {
	private String value;
	private CustomFieldResp customField;
}