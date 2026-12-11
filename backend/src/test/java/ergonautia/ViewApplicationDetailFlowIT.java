package ergonautia;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
 * Acceptance test (outer loop of the double loop TDD): from a job posting of interest to the detail of its
 * application, with the salary expectation defined on it. Spec: openspec/changes/view-application-detail.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Sql(statements = "TRUNCATE application, job_posting") // the ITs share one database: start each test empty
class ViewApplicationDetailFlowIT {

    @Autowired
    MockMvc mvc;

    @Test
    void theDetailOfAnApplicationShowsItsCurrentData() throws Exception {
        mvc.perform(post("/api/job-postings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "company": "Acme", "role": "Backend Developer" }
                                """))
                .andExpect(status().isCreated());
        String applicationId = JsonPath.read(
                mvc.perform(get("/api/applications")).andReturn().getResponse().getContentAsString(), "$[0].id");
        mvc.perform(put("/api/applications/{id}/salary-expectation", applicationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "amount": 2500000, "currency": "CLP", "basis": "NET" }
                                """))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/applications/{id}", applicationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(applicationId))
                .andExpect(jsonPath("$.company").value("Acme"))
                .andExpect(jsonPath("$.role").value("Backend Developer"))
                .andExpect(jsonPath("$.status").value("INTERESTED"))
                .andExpect(jsonPath("$.salaryExpectation.amount").value(2500000))
                .andExpect(jsonPath("$.salaryExpectation.currency").value("CLP"))
                .andExpect(jsonPath("$.salaryExpectation.basis").value("NET"))
                .andExpect(jsonPath("$.submission").doesNotExist())
                .andExpect(jsonPath("$.closingReason").doesNotExist());
    }
}
