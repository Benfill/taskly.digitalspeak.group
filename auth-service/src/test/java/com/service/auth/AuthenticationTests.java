package com.service.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;
import com.service.auth.model.User;
import com.service.auth.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthenticationTests {

	private static final String PASSWORD = "a-test-passphrase";

	@Autowired
	private MockMvc mvc;
	@Autowired
	private UserRepository users;

	@Test
	void noAdministratorIsCreatedWithoutConfiguration() {
		assertThat(users.findByEmail("admin@gmail.com")).isEmpty();
	}

	@Test
	void wrongPasswordIsUnauthorized() throws Exception {
		String email = register();

		login(email, "wrong").andExpect(status().isUnauthorized());
		login("unknown@example.com", PASSWORD).andExpect(status().isUnauthorized());
	}

	@Test
	void tokenStopsWorkingWhenTheAccountIsDisabled() throws Exception {
		String email = register();
		String token = JsonPath.read(
				login(email, PASSWORD).andExpect(status().isOk()).andReturn().getResponse().getContentAsString(),
				"$.token");
		User user = users.findByEmail(email).orElseThrow();
		validate(token).andExpect(status().isOk()).andExpect(content().string("\"" + user.getId() + "\""));

		user.setEnabled(false);
		users.save(user);

		validate(token).andExpect(status().isUnauthorized());
	}

	private String register() throws Exception {
		String email = UUID.randomUUID() + "@example.com";
		mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"%s\",\"password\":\"%s\",\"firstName\":\"Test\"}".formatted(email, PASSWORD)))
				.andExpect(status().isOk());
		return email;
	}

	private ResultActions login(String email, String password) throws Exception {
		return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password)));
	}

	private ResultActions validate(String token) throws Exception {
		return mvc.perform(get("/api/auth/validate-token").header("Authorization", "Bearer " + token));
	}
}
