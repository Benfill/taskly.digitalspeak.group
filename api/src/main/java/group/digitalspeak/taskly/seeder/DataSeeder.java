package group.digitalspeak.taskly.seeder;

import org.springframework.beans.factory.annotation.Value;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import group.digitalspeak.taskly.model.entity.CustomField;
import group.digitalspeak.taskly.model.entity.Folder;
import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.Status;
import group.digitalspeak.taskly.model.entity.Tag;
import group.digitalspeak.taskly.model.entity.TaskList;
import group.digitalspeak.taskly.model.entity.TaskType;
import group.digitalspeak.taskly.model.entity.User;
import group.digitalspeak.taskly.model.entity.Workspace;
import group.digitalspeak.taskly.model.entity.WorkspaceMember;
import group.digitalspeak.taskly.model.entity.enums.FieldTypeEnum;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import group.digitalspeak.taskly.repository.CustomFieldRepository;
import group.digitalspeak.taskly.repository.FolderRepository;
import group.digitalspeak.taskly.repository.SpaceRepository;
import group.digitalspeak.taskly.repository.StatusRepository;
import group.digitalspeak.taskly.repository.TagRepository;
import group.digitalspeak.taskly.repository.TaskListRepository;
import group.digitalspeak.taskly.repository.TaskTypeRepository;
import group.digitalspeak.taskly.repository.UserRepository;
import group.digitalspeak.taskly.repository.WorkspaceMemberRepository;
import group.digitalspeak.taskly.repository.WorkspaceRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

	private final WorkspaceRepository workspaceRepo;
	private final WorkspaceMemberRepository workspaceMemberRepo;
	private final SpaceRepository spaceRepo;
	private final FolderRepository folderRepo;
	private final TaskListRepository listRepo;
	private final TaskTypeRepository typeRepo;
	private final StatusRepository statusRepo;
	private final TagRepository tagRepo;
	private final CustomFieldRepository customFieldRepo;
	private final UserRepository userRepository;

	/** Demo data is created for this account only. Empty means no demo data. */
	@Value("${app.demo.admin-email:}")
	private String adminEmail;

	@Override
	public void run(String... args) {
		if (adminEmail.isBlank()) {
			return;
		}

		Optional<User> adminOpt = userRepository.findByEmail(adminEmail);
		if (adminOpt.isPresent()) {
			seedData(adminOpt.get());
		} else {
			System.err.println("Admin user not found. Skipping seeding.");
		}

	}

	private void seedData(User adminUser) {
		// 1. Workspace with admin as creator
		String workspaceName = "Dev Team";
		Optional<Workspace> existingWorkspace = workspaceRepo.findByName(workspaceName);

		Workspace workspace;
		if (existingWorkspace.isEmpty()) {
			workspace = Workspace.builder().name(workspaceName).description("Workspace for development team")
					.color("#00AEEF").avatar("https://cdn.example.com/avatar/dev-team.png").creatorId(adminUser.getId())
					.settings(Map.of("theme", "dark")).build();
			workspace = workspaceRepo.save(workspace);

			// Add adminUser as OWNER member
			WorkspaceMember adminMember = WorkspaceMember.builder().workspace(workspace).user(adminUser)
					.role(WorkspaceRole.OWNER).build();
			workspaceMemberRepo.save(adminMember);
		} else {
			workspace = existingWorkspace.get();
			System.out.println("Workspace '" + workspaceName + "' already exists. Skipping creation.");
		}

		// You should apply similar checks for other entities if they also have unique
		// constraints
		// For example, for Space:
		String spaceName = "Sprint 1";
		Optional<Space> existingSpace = spaceRepo.findByNameAndWorkspace(spaceName, workspace);
		Space space;
		if (existingSpace.isEmpty()) {
			space = Space.builder().name(spaceName).color("#FF5733").isPrivate(false).workspace(workspace)
					.enabledFeatures(List.of("tasks", "folders")).settings(Map.of("view", "kanban")).build();
			space = spaceRepo.save(space);
		} else {
			space = existingSpace.get();
			System.out.println("Space '" + spaceName + "' already exists in workspace '" + workspaceName
					+ "'. Skipping creation.");
		}

		// 3. Folder
		// You might need a more robust way to find folders (e.g., by name and
		// parent/space)
		String rootFolderName = "Main Folder";
		Optional<Folder> existingRootFolder = folderRepo.findByNameAndSpaceAndParentIsNull(rootFolderName, space);
		Folder rootFolder;
		if (existingRootFolder.isEmpty()) {
			rootFolder = Folder.builder().name(rootFolderName).space(space).isHidden(false)
					.settings(Map.of("collapsed", false)).build();
			rootFolder = folderRepo.save(rootFolder);
		} else {
			rootFolder = existingRootFolder.get();
			System.out.println(
					"Folder '" + rootFolderName + "' already exists in space '" + spaceName + "'. Skipping creation.");
		}

		String subFolderName = "Backend Tasks";
		Optional<Folder> existingSubFolder = folderRepo.findByNameAndSpaceAndParent(subFolderName, space, rootFolder);
		Folder subFolder;
		if (existingSubFolder.isEmpty()) {
			subFolder = Folder.builder().name(subFolderName).space(space).parent(rootFolder).isHidden(false).build();
			subFolder = folderRepo.save(subFolder);
		} else {
			subFolder = existingSubFolder.get();
			System.out.println(
					"Folder '" + subFolderName + "' already exists in '" + rootFolderName + "'. Skipping creation.");
		}

		// 4. TaskList
		String taskListName = "To Do";
		Optional<TaskList> existingTaskList = listRepo.findByNameAndSpaceAndFolder(taskListName, space, subFolder);
		TaskList list;
		if (existingTaskList.isEmpty()) {
			list = TaskList.builder().name(taskListName).space(space).folder(subFolder).isFolder(false)
					.settings(Map.of("color", "blue")).build();
			list = listRepo.save(list);
		} else {
			list = existingTaskList.get();
			System.out.println(
					"TaskList '" + taskListName + "' already exists in '" + subFolderName + "'. Skipping creation.");
		}

		// 5. TaskType
		String bugTypeName = "Bug";
		Optional<TaskType> existingBugType = typeRepo.findByName(bugTypeName);
		TaskType bugType;
		if (existingBugType.isEmpty()) {
			bugType = TaskType.builder().name(bugTypeName).color("#e74c3c").isDefault(true).build();
			bugType = typeRepo.save(bugType);
		} else {
			bugType = existingBugType.get();
			System.out.println("TaskType '" + bugTypeName + "' already exists. Skipping creation.");
		}

		// 6. Status
		String openStatusName = "Open";
		Optional<Status> existingOpenStatus = statusRepo.findByNameAndSpaceAndType(openStatusName, space, bugType);
		Status openStatus;
		if (existingOpenStatus.isEmpty()) {
			openStatus = Status.builder().name(openStatusName).color("#27ae60").orderIndex(1).isDefault(true)
					.space(space).type(bugType).build();
			openStatus = statusRepo.save(openStatus);
		} else {
			openStatus = existingOpenStatus.get();
			System.out.println("Status '" + openStatusName + "' already exists in space '" + spaceName + "' with type '"
					+ bugTypeName + "'. Skipping creation.");
		}

		// 7. Tag
		String urgentTagName = "Urgent";
		Optional<Tag> existingUrgentTag = tagRepo.findByNameAndSpace(urgentTagName, space);
		if (existingUrgentTag.isEmpty()) {
			Tag urgentTag = Tag.builder().name(urgentTagName).color("#c0392b").space(space).build();
			tagRepo.save(urgentTag);
		} else {
			System.out.println(
					"Tag '" + urgentTagName + "' already exists in space '" + spaceName + "'. Skipping creation.");
		}

		// 8. CustomField
		String priorityFieldName = "Priority";
		Optional<CustomField> existingPriorityField = customFieldRepo.findByNameAndSpace(priorityFieldName, space);
		if (existingPriorityField.isEmpty()) {
			CustomField priorityField = CustomField.builder().name(priorityFieldName).type(FieldTypeEnum.SELECT)
					.space(space).settings(Map.of("options", List.of("Low", "Medium", "High"))).build();
			customFieldRepo.save(priorityField);
		} else {
			System.out.println("CustomField '" + priorityFieldName + "' already exists in space '" + spaceName
					+ "'. Skipping creation.");
		}
	}

}