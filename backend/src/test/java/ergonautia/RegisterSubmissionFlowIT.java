package ergonautia;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Acceptance test (outer loop of the double loop TDD): from a job posting of interest to the submission of its
 * application, which then shows as submitted in the list. Spec: openspec/changes/register-application-submission.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Sql(statements = "TRUNCATE application, job_posting") // the ITs share one database: start each test empty
class RegisterSubmissionFlowIT {

    @Autowired
    MockMvc mvc;

    @Test
    void aSubmissionRegisteredOnAnApplicationMovesItToSubmitted() throws Exception {
        mvc.perform(post("/api/job-postings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "company": "Acme", "role": "Backend Developer" }
                                """))
                .andExpect(status().isCreated());
        String applicationId = JsonPath.read(
                mvc.perform(get("/api/applications")).andReturn().getResponse().getContentAsString(), "$[0].id");

        mvc.perform(post("/api/applications/{id}/submission", applicationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "submittedOn": "2026-12-09", "channel": "LinkedIn" }
                                """))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("SUBMITTED"));
    }
}
