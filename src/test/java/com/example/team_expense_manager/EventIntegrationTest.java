package com.example.team_expense_manager;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.example.team_expense_manager.entity.RoleEntity;
import com.example.team_expense_manager.enums.Role;
import com.example.team_expense_manager.repository.RoleRepository;
import com.example.team_expense_manager.service.EmailService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasItem;

@SpringBootTest
@AutoConfigureMockMvc
class EventIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private RoleRepository roleRepository;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@MockitoBean
	private EmailService emailService;

	// TEST 1: CREATE EVENT
	@Test
	void shouldRegisterLoginAndCreateEventSuccessfully() throws Exception {

		createRoleIfNotExists(Role.USER);
		createRoleIfNotExists(Role.EVENT_ADMIN);

		String registrationRequest = """
				{
				    "fullName": "Rahul Event Test",
				    "email": "rahul.event.integration@example.com",
				    "password": "Rahul@12345",
				    "phoneNumber": "9876543210"
				}
				""";

		mockMvc.perform(
				post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content(registrationRequest))
				.andExpect(status().isCreated());

		LoginData login = loginUser("rahul.event.integration@example.com");

		String eventRequest = """
				{
				    "eventName": "Hyderabad Trip Integration Test",
				    "description": "Testing event creation API",
				    "startDate": "2027-01-10",
				    "endDate": "2027-01-12"
				}
				""";

		mockMvc.perform(post("/api/events").header("Authorization", "Bearer " + login.token())
				.contentType(MediaType.APPLICATION_JSON).content(eventRequest)).andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.eventName").value("Hyderabad Trip Integration Test"))
				.andExpect(jsonPath("$.totalMembers").value(1)).andExpect(jsonPath("$.totalExpenses").value(0));
	}

	// TEST 2: GET EVENT BY ID
	@Test
	void shouldGetEventByIdSuccessfully() throws Exception {

		TestData data = createTestEvent();

		mockMvc.perform(get("/api/events/" + data.eventId()).header("Authorization", "Bearer " + data.admin().token()))
				.andExpect(status().isOk()).andExpect(jsonPath("$.id").value(data.eventId()))
				.andExpect(jsonPath("$.eventName").value("Integration Test Event"));
	}

	// TEST 3: GET ALL EVENTS
	@Test
	void shouldGetAllEventsSuccessfully() throws Exception {

		TestData data = createTestEvent();

		mockMvc.perform(get("/api/events").header("Authorization", "Bearer " + data.admin().token()))
				.andExpect(status().isOk()).andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$[*].eventName").value(hasItem("Integration Test Event")));
	}

	// TEST 4: SEARCH EVENTS
	@Test
	void shouldSearchEventsSuccessfully() throws Exception {

		TestData data = createTestEvent();

		mockMvc.perform(get("/api/events/search").param("keyword", "Integration Test").header("Authorization",
				"Bearer " + data.admin().token())).andExpect(status().isOk()).andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$[*].eventName").value(hasItem("Integration Test Event")));
	}

	// TEST 5: GET EVENT MEMBERS
	@Test
	void shouldGetEventMembersSuccessfully() throws Exception {

		TestData data = createTestEvent();

		mockMvc.perform(get("/api/events/" + data.eventId() + "/members").header("Authorization",
				"Bearer " + data.admin().token())).andExpect(status().isOk()).andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$[0].email").value(data.admin().email()));
	}

	// TEST 6: ADD MEMBER
	@Test
	void shouldAddMemberToEventSuccessfully() throws Exception {

		TestData data = createTestEvent();

		mockMvc.perform(post("/api/events/" + data.eventId() + "/members/" + data.member().userId())
				.header("Authorization", "Bearer " + data.admin().token())).andExpect(status().isOk())
				.andExpect(jsonPath("$.totalMembers").value(2));
	}

	// TEST 7: REMOVE MEMBER
	@Test
	void shouldRemoveMemberFromEventSuccessfully() throws Exception {

		TestData data = createTestEvent();

		// First add the member
		mockMvc.perform(post("/api/events/" + data.eventId() + "/members/" + data.member().userId())
				.header("Authorization", "Bearer " + data.admin().token())).andExpect(status().isOk());

		// Then remove the member
		mockMvc.perform(delete("/api/events/" + data.eventId() + "/members/" + data.member().userId())
				.header("Authorization", "Bearer " + data.admin().token())).andExpect(status().isOk())
				.andExpect(jsonPath("$.totalMembers").value(1));
	}

	// TEST 8: UPDATE EVENT
	@Test
	void shouldUpdateEventSuccessfully() throws Exception {

		TestData data = createTestEvent();

		String updateRequest = """
				{
				    "eventName": "Updated Integration Event",
				    "description": "Updated event description",
				    "startDate": "2027-02-10",
				    "endDate": "2027-02-12"
				}
				""";

		mockMvc.perform(put("/api/events/" + data.eventId()).header("Authorization", "Bearer " + data.admin().token())
				.contentType(MediaType.APPLICATION_JSON).content(updateRequest)).andExpect(status().isOk())
				.andExpect(jsonPath("$.eventName").value("Updated Integration Event"))
				.andExpect(jsonPath("$.description").value("Updated event description"));
	}

	// TEST 9: DELETE EVENT
	@Test
	void shouldDeleteEventSuccessfully() throws Exception {

		TestData data = createTestEvent();

		mockMvc.perform(
				delete("/api/events/" + data.eventId()).header("Authorization", "Bearer " + data.admin().token()))
				.andExpect(status().isNoContent());
	}

	// TEST 10: UNAUTHORIZED ACCESS
	@Test
	void shouldRejectUnauthenticatedEventAccess() throws Exception {

		mockMvc.perform(get("/api/events")).andExpect(status().isUnauthorized());
	}

	// HELPER: CREATE TEST EVENT AND USERS
	private TestData createTestEvent() throws Exception {

		createRoleIfNotExists(Role.USER);
		createRoleIfNotExists(Role.EVENT_ADMIN);

		String uniqueId = UUID.randomUUID().toString().replace("-", "").substring(0, 10);

		String adminEmail = "admin" + uniqueId + "@example.com";
		String memberEmail = "member" + uniqueId + "@example.com";

		registerUser("Integration Admin", adminEmail);
		registerUser("Integration Member", memberEmail);

		LoginData admin = loginUser(adminEmail);
		LoginData member = loginUser(memberEmail);

		String eventRequest = """
				{
				    "eventName": "Integration Test Event",
				    "description": "Event for integration testing",
				    "startDate": "2027-01-10",
				    "endDate": "2027-01-12"
				}
				""";

		MvcResult eventResult = mockMvc
				.perform(post("/api/events").header("Authorization", "Bearer " + admin.token())
						.contentType(MediaType.APPLICATION_JSON).content(eventRequest))
				.andExpect(status().isCreated()).andReturn();

		JsonNode eventResponse = objectMapper.readTree(eventResult.getResponse().getContentAsString());

		Long eventId = eventResponse.get("id").asLong();

		return new TestData(admin, member, eventId);
	}

	// HELPER: REGISTER USER
	private void registerUser(String fullName, String email) throws Exception {

		String request = """
				{
				    "fullName": "%s",
				    "email": "%s",
				    "password": "Rahul@12345",
				    "phoneNumber": "9876543210"
				}
				""".formatted(fullName, email);

		mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content(request))
				.andExpect(status().isCreated());
	}

	// HELPER: LOGIN USER AND EXTRACT TOKEN AND USER ID
	private LoginData loginUser(String email) throws Exception {

		String request = """
				{
				    "email": "%s",
				    "password": "Rahul@12345"
				}
				""".formatted(email);

		MvcResult result = mockMvc
				.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(request))
				.andExpect(status().isOk()).andReturn();

		JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());

		return new LoginData(response.get("token").asText(), response.get("userId").asLong(),
				response.get("email").asText());
	}

	// HELPER: INITIALIZE ROLES
	private void createRoleIfNotExists(Role role) {

		if (roleRepository.findByName(role).isEmpty()) {

			RoleEntity roleEntity = new RoleEntity();
			roleEntity.setName(role);

			roleRepository.save(roleEntity);
		}
	}

	// TEST DATA RECORDS
	private record LoginData(String token, Long userId, String email) {
	}

	private record TestData(LoginData admin, LoginData member, Long eventId) {
	}
}