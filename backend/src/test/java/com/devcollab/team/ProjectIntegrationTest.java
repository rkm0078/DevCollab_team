package com.devcollab.team;

import com.devcollab.team.project.ProjectService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class ProjectIntegrationTest {

    @Autowired
    WebApplicationContext context;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    ProjectService projectService;

    private final ObjectMapper json = new ObjectMapper();

    @Test
    void createsOwnerMembershipAndListsOnlyProjectsForTheCaller() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        String suffix = UUID.randomUUID() + "@example.test";
        String miraEmail = "mira-" + suffix;
        String samEmail = "sam-" + suffix;
        String devEmail = "dev-" + suffix;

        try {
            String mira = registerAndLogin(mvc, "Mira", miraEmail);
            String sam = registerAndLogin(mvc, "Sam", samEmail);
            String dev = registerAndLogin(mvc, "Dev", devEmail);

            mvc.perform(get("/api/projects")).andExpect(status().isUnauthorized());
            mvc.perform(post("/api/projects").header(AUTHORIZATION, mira)
                            .contentType(APPLICATION_JSON).content("{\"name\":\"   \"}"))
                    .andExpect(status().isBadRequest());

            long miraProject = createProject(mvc, mira, "Portfolio Sprint");
            long samProject = createProject(mvc, sam, "Release Planning");

            assertProjectList(mvc, mira, miraProject);
            assertProjectList(mvc, sam, samProject);
            mvc.perform(get("/api/projects").header(AUTHORIZATION, dev))
                    .andExpect(status().isOk()).andExpect(content().json("[]"));

            assertOwner(miraProject, miraEmail, "Portfolio Sprint");
            assertOwner(samProject, samEmail, "Release Planning");
        } finally {
            jdbc.update("""
                    DELETE FROM projects WHERE id IN (
                        SELECT project_id FROM project_members
                        JOIN users ON users.id = project_members.user_id
                        WHERE users.email IN (?, ?, ?))
                    """, miraEmail, samEmail, devEmail);
            jdbc.update("DELETE FROM users WHERE email IN (?, ?, ?)", miraEmail, samEmail, devEmail);
        }
    }

    @Test
    void rollsBackProjectWhenOwnerMembershipViolatesForeignKey() {
        String name = "Rollback check " + UUID.randomUUID();
        assertThatThrownBy(() -> projectService.createProject(name, -1L))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM projects WHERE name = ?", Long.class, name))
                .isZero();
    }

    private String registerAndLogin(MockMvc mvc, String name, String email) throws Exception {
        String credentials = "\"email\":\"" + email + "\",\"password\":\"demo-passphrase\"";
        mvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"," + credentials + "}"))
                .andExpect(status().isCreated());
        String response = mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                        .content("{" + credentials + "}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(response).get("token").asText();
    }

    private long createProject(MockMvc mvc, String token, String name) throws Exception {
        String response = mvc.perform(post("/api/projects").header(AUTHORIZATION, token)
                        .contentType(APPLICATION_JSON).content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(name))
                .andExpect(jsonPath("$.role").value("OWNER"))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asLong();
    }

    private void assertProjectList(MockMvc mvc, String token, long projectId) throws Exception {
        mvc.perform(get("/api/projects").header(AUTHORIZATION, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(projectId))
                .andExpect(jsonPath("$[0].role").value("OWNER"));
    }

    private void assertOwner(long projectId, String email, String name) {
        assertThat(jdbc.queryForList("""
                SELECT p.name, pm.role, u.email
                FROM projects p
                JOIN project_members pm ON pm.project_id = p.id
                JOIN users u ON u.id = pm.user_id
                WHERE p.id = ?
                """, projectId)).singleElement().satisfies(row -> {
                    assertThat(row.get("name")).isEqualTo(name);
                    assertThat(row.get("role")).isEqualTo("OWNER");
                    assertThat(row.get("email")).isEqualTo(email);
                });
    }
}
