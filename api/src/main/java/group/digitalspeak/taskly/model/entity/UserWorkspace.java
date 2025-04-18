package group.digitalspeak.taskly.model.entity;


import group.digitalspeak.taskly.model.entity.enums.EWorkspaceRole;
import group.digitalspeak.taskly.utils.UserWorkspaceId;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "user_workspaces")
public class UserWorkspace {

    @EmbeddedId
    private UserWorkspaceId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("workspaceId")
    @JoinColumn(name = "workspace_id")
    private Workspace workspace;

    @Enumerated(EnumType.STRING)
    @Column(name = "workspace_role", nullable = false)
    private EWorkspaceRole role;

}
