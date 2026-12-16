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
 * Acceptance test (outer loop of the double loop TDD): the applications list carries the submission of each
 * application, so the calendar can place it on its day. Spec: openspec/changes/view-submissions-calendar.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Sql(statements = "TRUNCATE application, job_posting") // the ITs share one database: start each test empty
class ViewSubmissionsCalendarFlowIT {

    @Autowired
    MockMvc mvc;

    @Test
    void theListCarriesTheSubmissionOfEachApplication() throws Exception {
        registerJobPosting("Initech", "QA");
        registerJobPosting("Acme", "Backend Developer");
        // The list comes newest first: Acme is $[0], Initech is $[1].
        String acmeId = JsonPath.read(
                mvc.perform(get("/api/applications")).andReturn().getResponse().getContentAsString(), "$[0].id");
        mvc.perform(post("/api/applications/{id}/submission", acmeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "submittedOn": "2026-12-07", "channel": "LinkedIn" }
                                """))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].company").value("Acme"))
                .andExpect(jsonPath("$[0].submission.submittedOn").value("2026-12-07"))
                .andExpect(jsonPath("$[0].submission.channel").value("LinkedIn"))
                .andExpect(jsonPath("$[1].company").value("Initech"))
                .andExpect(jsonPath("$[1].submission").doesNotExist());
    }

    private void registerJobPosting(String company, String role) throws Exception {
        mvc.perform(post("/api/job-postings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "company": "%s", "role": "%s" }
                                """.formatted(company, role)))
                .andExpect(status().isCreated());
    }
}
