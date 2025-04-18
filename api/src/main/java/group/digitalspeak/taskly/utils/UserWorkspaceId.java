package group.digitalspeak.taskly.utils;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserWorkspaceId implements Serializable {
    private UUID userId;
    private UUID workspaceId;

    @Override 
	public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserWorkspaceId)) return false;
        UserWorkspaceId that = (UserWorkspaceId) o;
        return Objects.equals(userId, that.userId)
            && Objects.equals(workspaceId, that.workspaceId);
    }
    @Override 
	public int hashCode() {
        return Objects.hash(userId, workspaceId);
    }
}