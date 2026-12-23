package group.digitalspeak.taskly;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

import group.digitalspeak.taskly.model.entity.User;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;
import group.digitalspeak.taskly.repository.UserRepository;
import group.digitalspeak.taskly.repository.WorkspaceMemberRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WorkspaceAuthorizationTests {

	private static final String PASSWORD_HASH = "stored-password-hash";

	@Autowired
	private MockMvc mvc;
	@Autowired
	private UserRepository users;
	@Autowired
	private WorkspaceMemberRepository members;

	private UUID owner;
	private UUID admin;
	private UUID member;
	private UUID guest;
	private UUID outsider;

	private String workspace;
	private String space;
	private String folder;
	private String list;
	private String tag;
	private String taskStatus;
	private String type;
	private String task;
	private String taskName;

	@BeforeEach
	void createWorkspace() throws Exception {
		owner = user();
		admin = user();
		member = user();
		guest = user();
		outsider = user();

		workspace = create(owner, "/api/workspaces", "{\"name\":\"%s\"}".formatted(unique()));
		addMember(owner, admin, WorkspaceRole.ADMIN).andExpect(status().isCreated());
		addMember(owner, member, WorkspaceRole.MEMBER).andExpect(status().isCreated());
		addMember(owner, guest, WorkspaceRole.GUEST).andExpect(status().isCreated());

		space = create(owner, "/api/spaces", spaceBody(workspace));
		folder = create(owner, "/api/folders", inSpace(space));
		list = create(owner, "/api/task-lists", inSpace(space));
		tag = create(owner, "/api/tags", inSpace(space));
		taskStatus = create(owner, "/api/statuses", inSpace(space));
		type = create(owner, "/api/task-types", "{\"name\":\"Bug\"}");
		taskName = unique();
		task = create(owner, "/api/tasks", taskBody(taskName, list));
	}

	@Test
	void requestsWithoutLoginAreRejected() throws Exception {
		mvc.perform(request(HttpMethod.GET, "/api/workspaces")).andExpect(status().isUnauthorized());
	}

	@ParameterizedTest
	@CsvSource({ "OWNER", "ADMIN", "MEMBER", "GUEST" })
	void outsiderCannotJoinAWorkspace(WorkspaceRole role) throws Exception {
		addMember(outsider, outsider, role).andExpect(status().isForbidden());

		assertThat(roleOf(outsider)).isNull();
	}

	@Test
	void outsiderCannotManageMembers() throws Exception {
		call(outsider, "GET", members()).andExpect(status().isForbidden());
		call(outsider, "GET", members() + "/user/" + owner + "/is-admin").andExpect(status().isForbidden());
		call(outsider, "DELETE", members() + "/user/" + member).andExpect(status().isForbidden());
		changeRole(outsider, member, WorkspaceRole.ADMIN).andExpect(status().isForbidden());

		assertThat(roleOf(member)).isEqualTo(WorkspaceRole.MEMBER);
	}

	@Test
	void membersCannotRaiseTheirOwnRole() throws Exception {
		for (UUID user : List.of(member, guest)) {
			changeRole(user, user, WorkspaceRole.ADMIN).andExpect(status().isForbidden());
		}
		changeRole(admin, admin, WorkspaceRole.OWNER).andExpect(status().isForbidden());
		changeRole(owner, member, WorkspaceRole.OWNER).andExpect(status().isForbidden());

		assertThat(roleOf(member)).isEqualTo(WorkspaceRole.MEMBER);
		assertThat(roleOf(guest)).isEqualTo(WorkspaceRole.GUEST);
		assertThat(roleOf(admin)).isEqualTo(WorkspaceRole.ADMIN);
	}

	@Test
	void adminManagesMembersButNotAdminsOrTheOwner() throws Exception {
		UUID newcomer = user();
		addMember(admin, newcomer, WorkspaceRole.ADMIN).andExpect(status().isForbidden());
		addMember(admin, newcomer, WorkspaceRole.MEMBER).andExpect(status().isCreated());
		changeRole(admin, newcomer, WorkspaceRole.ADMIN).andExpect(status().isForbidden());
		changeRole(admin, newcomer, WorkspaceRole.GUEST).andExpect(status().isOk());

		UUID secondAdmin = user();
		addMember(owner, secondAdmin, WorkspaceRole.ADMIN).andExpect(status().isCreated());
		changeRole(admin, secondAdmin, WorkspaceRole.GUEST).andExpect(status().isForbidden());
		call(admin, "DELETE", members() + "/user/" + secondAdmin).andExpect(status().isForbidden());
		call(admin, "DELETE", members() + "/user/" + owner).andExpect(status().isBadRequest());

		assertThat(roleOf(secondAdmin)).isEqualTo(WorkspaceRole.ADMIN);
		assertThat(roleOf(owner)).isEqualTo(WorkspaceRole.OWNER);
	}

	@Test
	void aMemberCanLeaveButNotRemoveOthers() throws Exception {
		call(member, "DELETE", members() + "/user/" + guest).andExpect(status().isForbidden());
		call(member, "DELETE", members() + "/user/" + member).andExpect(status().isNoContent());

		assertThat(roleOf(member)).isNull();
		call(member, "GET", "/api/spaces/" + space).andExpect(status().isForbidden());
	}

	@Test
	void memberListNeverContainsPasswords() throws Exception {
		call(guest, "GET", members()).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(4)))
				.andExpect(content().string(not(containsString("password"))))
				.andExpect(content().string(not(containsString(PASSWORD_HASH))));
	}

	@Test
	void everyMemberCanRead() throws Exception {
		for (UUID user : List.of(owner, admin, member, guest)) {
			for (String path : readPaths()) {
				call(user, "GET", path).andExpect(status().isOk());
			}
		}
	}

	@Test
	void outsiderCannotRead() throws Exception {
		for (String path : readPaths()) {
			call(outsider, "GET", path).andExpect(status().isForbidden());
		}
	}

	@Test
	void outsiderAndGuestCannotWrite() throws Exception {
		for (UUID user : List.of(outsider, guest)) {
			call(user, "POST", "/api/folders", inSpace(space)).andExpect(status().isForbidden());
			call(user, "POST", "/api/task-lists", inSpace(space)).andExpect(status().isForbidden());
			call(user, "POST", "/api/tags", inSpace(space)).andExpect(status().isForbidden());
			call(user, "POST", "/api/statuses", inSpace(space)).andExpect(status().isForbidden());
			call(user, "POST", "/api/tasks", taskBody("x", list)).andExpect(status().isForbidden());

			call(user, "PUT", "/api/folders/" + folder, inSpace(space)).andExpect(status().isForbidden());
			call(user, "PUT", "/api/task-lists/" + list, inSpace(space)).andExpect(status().isForbidden());
			call(user, "PUT", "/api/tags/" + tag, inSpace(space)).andExpect(status().isForbidden());
			call(user, "PUT", "/api/statuses/" + taskStatus, inSpace(space)).andExpect(status().isForbidden());
			call(user, "PUT", "/api/tasks/" + task, statusBody(taskStatus)).andExpect(status().isForbidden());
			call(user, "PUT", "/api/tasks/status/" + task, taskBody("x", list)).andExpect(status().isForbidden());
			call(user, "PUT", "/api/tasks/assign/" + task + "/" + member).andExpect(status().isForbidden());
			call(user, "PUT", "/api/tasks/unassign/" + task + "/" + member).andExpect(status().isForbidden());
			call(user, "PUT", "/api/tasks/tag/" + task + "/" + tag).andExpect(status().isForbidden());
			call(user, "PUT", "/api/tasks/assign/type", "{\"taskId\":\"%s\",\"typeId\":\"%s\"}".formatted(task, type))
					.andExpect(status().isForbidden());

			for (String path : List.of("/api/tasks/" + task, "/api/tags/" + tag, "/api/statuses/" + taskStatus,
					"/api/task-lists/" + list, "/api/folders/" + folder)) {
				call(user, "DELETE", path).andExpect(status().isForbidden());
			}
		}
	}

	@Test
	void onlyManagersChangeSpacesAndTheWorkspace() throws Exception {
		for (UUID user : List.of(outsider, guest, member)) {
			call(user, "POST", "/api/spaces", spaceBody(workspace)).andExpect(status().isForbidden());
			call(user, "PUT", "/api/spaces/" + space, spaceBody(workspace)).andExpect(status().isForbidden());
			call(user, "PUT", "/api/spaces/assign/statuses", assignStatus(space, taskStatus))
					.andExpect(status().isForbidden());
			call(user, "DELETE", "/api/spaces/" + space).andExpect(status().isForbidden());
			call(user, "PUT", "/api/workspaces/" + workspace, "{\"name\":\"renamed\"}")
					.andExpect(status().isForbidden());
			call(user, "DELETE", "/api/workspaces/" + workspace).andExpect(status().isForbidden());
		}
		call(admin, "DELETE", "/api/workspaces/" + workspace).andExpect(status().isForbidden());
		call(admin, "PUT", "/api/spaces/" + space, spaceBody(workspace)).andExpect(status().isOk());
	}

	@Test
	void contributorsCanWorkOnTasks() throws Exception {
		String created = create(member, "/api/tasks", taskBody("Write docs", list));
		call(member, "PUT", "/api/tasks/" + created, statusBody(taskStatus)).andExpect(status().isOk())
				.andExpect(jsonPath("$.status.id").value(taskStatus));
		call(member, "PUT", "/api/tasks/status/" + created, taskBody("Write more docs", list))
				.andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Write more docs"))
				.andExpect(jsonPath("$.status.id").value(taskStatus));
		call(member, "PUT", "/api/tasks/assign/" + created + "/" + guest).andExpect(status().isOk())
				.andExpect(jsonPath("$.assignees", hasSize(1)));
		call(member, "PUT", "/api/tasks/unassign/" + created + "/" + guest).andExpect(status().isOk())
				.andExpect(jsonPath("$.assignees", hasSize(0)));
		call(member, "PUT", "/api/tasks/tag/" + created + "/" + tag).andExpect(status().isOk())
				.andExpect(jsonPath("$.tags", hasSize(1)));
		call(member, "PUT", "/api/tags/" + tag, inSpace(space)).andExpect(status().isOk());
		call(member, "PUT", "/api/statuses/" + taskStatus, inSpace(space)).andExpect(status().isOk());
		call(member, "DELETE", "/api/tasks/" + created).andExpect(status().isNoContent());
	}

	@Test
	void searchReturnsOnlyTasksOfTheUsersWorkspaces() throws Exception {
		call(guest, "GET", "/api/tasks/search/" + taskName).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)));
		call(outsider, "GET", "/api/tasks/search/" + taskName).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		String range = "{\"start\":\"2030-01-01T00:00:00\",\"end\":\"2030-01-03T00:00:00\"}";
		call(guest, "GET", "/api/tasks/filter/date", range).andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id=='" + task + "')]", hasSize(1)));
		call(outsider, "GET", "/api/tasks/filter/date", range).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void resourcesOfAnotherWorkspaceCannotBeMixedIn() throws Exception {
		String otherWorkspace = create(outsider, "/api/workspaces", "{\"name\":\"%s\"}".formatted(unique()));
		String otherSpace = create(outsider, "/api/spaces", spaceBody(otherWorkspace));
		String otherList = create(outsider, "/api/task-lists", inSpace(otherSpace));
		String otherTask = create(outsider, "/api/tasks", taskBody("Other", otherList));

		call(outsider, "PUT", "/api/tasks/tag/" + otherTask + "/" + tag).andExpect(status().isBadRequest());
		call(outsider, "PUT", "/api/tasks/" + otherTask, statusBody(taskStatus)).andExpect(status().isBadRequest());
		call(outsider, "PUT", "/api/tasks/assign/" + otherTask + "/" + owner).andExpect(status().isBadRequest());
		call(outsider, "PUT", "/api/tasks/status/" + otherTask, taskBody("Other", list))
				.andExpect(status().isBadRequest());
		call(outsider, "PUT", "/api/spaces/assign/statuses", assignStatus(otherSpace, taskStatus))
				.andExpect(status().isForbidden());
		call(outsider, "PUT", "/api/spaces/" + otherSpace, spaceBody(workspace)).andExpect(status().isForbidden());
		call(outsider, "POST", "/api/tasks",
				"{\"name\":\"x\",\"taskListId\":\"%s\",\"typeId\":\"%s\",\"parentId\":\"%s\"}".formatted(otherList, type,
						task))
				.andExpect(status().isBadRequest());
		call(outsider, "POST", "/api/folders",
				"{\"name\":\"x\",\"spaceId\":\"%s\",\"parentId\":\"%s\"}".formatted(otherSpace, folder))
				.andExpect(status().isBadRequest());
		call(outsider, "POST", "/api/task-lists",
				"{\"name\":\"x\",\"spaceId\":\"%s\",\"folderId\":\"%s\"}".formatted(otherSpace, folder))
				.andExpect(status().isBadRequest());
	}

	@Test
	void aSpaceRequestCannotOverwriteNestedLists() throws Exception {
		String otherWorkspace = create(outsider, "/api/workspaces", "{\"name\":\"%s\"}".formatted(unique()));
		String otherSpace = create(outsider, "/api/spaces", spaceBody(otherWorkspace));
		call(outsider, "PUT", "/api/spaces/" + otherSpace,
				"{\"name\":\"x\",\"workspaceId\":\"%s\",\"lists\":[{\"id\":\"%s\",\"name\":\"overwritten\"}]}"
						.formatted(otherWorkspace, list))
				.andExpect(status().isOk());

		call(owner, "GET", "/api/task-lists/" + list).andExpect(jsonPath("$.name").value("item"))
				.andExpect(jsonPath("$.spaceId").value(space));
	}

	@Test
	void onlyTheCreatorChangesATaskType() throws Exception {
		call(outsider, "PUT", "/api/task-types/" + type, "{\"name\":\"Hijacked\"}").andExpect(status().isForbidden());
		call(outsider, "DELETE", "/api/task-types/" + type).andExpect(status().isForbidden());
		call(owner, "PUT", "/api/task-types/" + type, "{\"name\":\"Defect\"}").andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Defect"));
	}

	@ParameterizedTest
	@CsvSource({ "/users", "/workspaces", "/workspaceMembers", "/tasks", "/profile", "/api/users" })
	void repositoriesAreNotExposed(String path) throws Exception {
		call(owner, "GET", path).andExpect(status().isNotFound());
	}

	private List<String> readPaths() {
		return List.of("/api/workspaces/" + workspace, "/api/workspaces/owner/" + owner, members(),
				"/api/spaces/" + space, "/api/spaces/workspace/" + workspace,
				"/api/spaces/search/space/" + workspace + "?name=item", "/api/folders/" + folder,
				"/api/folders/Folder/" + space, "/api/folders/space/" + space + "/item", "/api/task-lists/" + list,
				"/api/task-lists/space/" + space, "/api/task-lists/Folder/" + folder, "/api/tags/" + tag,
				"/api/tags/space/" + space, "/api/tags/search?name=item&spaceId=" + space,
				"/api/statuses/" + taskStatus, "/api/tasks/" + task, "/api/tasks/list/" + list);
	}

	private UUID user() {
		User user = new User();
		user.setEmail(unique() + "@example.com");
		user.setFirstName("Test");
		user.setPassword(PASSWORD_HASH);
		return users.save(user).getId();
	}

	private WorkspaceRole roleOf(UUID user) {
		return members.findByWorkspaceIdAndUserId(UUID.fromString(workspace), user).map(m -> m.getRole()).orElse(null);
	}

	private String members() {
		return "/api/workspace-members/workspace/" + workspace;
	}

	private ResultActions addMember(UUID caller, UUID user, WorkspaceRole role) throws Exception {
		return call(caller, "POST", members() + "/user/" + user + "?role=" + role);
	}

	private ResultActions changeRole(UUID caller, UUID user, WorkspaceRole role) throws Exception {
		return call(caller, "PUT", members() + "/user/" + user + "/role?newRole=" + role);
	}

	private String create(UUID caller, String path, String body) throws Exception {
		String response = call(caller, "POST", path, body).andExpect(status().isCreated()).andReturn().getResponse()
				.getContentAsString();
		return JsonPath.read(response, "$.id");
	}

	private ResultActions call(UUID caller, String method, String path) throws Exception {
		return call(caller, method, path, "");
	}

	private ResultActions call(UUID caller, String method, String path, String body) throws Exception {
		return mvc.perform(request(HttpMethod.valueOf(method), path).contentType(MediaType.APPLICATION_JSON)
				.content(body).with(authentication(new UsernamePasswordAuthenticationToken(caller, null, List.of()))));
	}

	private static String unique() {
		return UUID.randomUUID().toString();
	}

	private static String spaceBody(String workspace) {
		return "{\"name\":\"item\",\"workspaceId\":\"%s\"}".formatted(workspace);
	}

	private static String inSpace(String space) {
		return "{\"name\":\"item\",\"spaceId\":\"%s\"}".formatted(space);
	}

	private static String statusBody(String status) {
		return "{\"id\":\"%s\",\"name\":\"item\"}".formatted(status);
	}

	private static String assignStatus(String space, String status) {
		return "{\"spaceId\":\"%s\",\"statusIds\":[\"%s\"]}".formatted(space, status);
	}

	private String taskBody(String name, String list) {
		return "{\"name\":\"%s\",\"taskListId\":\"%s\",\"typeId\":\"%s\",\"dueDate\":\"2030-01-02T10:00:00\"}"
				.formatted(name, list, type);
	}
}
