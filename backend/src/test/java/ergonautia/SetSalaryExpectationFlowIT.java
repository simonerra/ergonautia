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
 * Acceptance test (outer loop of the double loop TDD): from a job posting of interest to a salary expectation
 * defined on its application, and visible in the list. Spec: openspec/specs/applications/salary-expectation.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Sql(statements = "TRUNCATE application, job_posting") // the ITs share one database: start each test empty
class SetSalaryExpectationFlowIT {

    @Autowired
    MockMvc mvc;

    @Test
    void aSalaryExpectationDefinedOnAnApplicationAppearsInTheList() throws Exception {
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

        mvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("INTERESTED"))
                .andExpect(jsonPath("$[0].salaryExpectation.amount").value(2500000))
                .andExpect(jsonPath("$[0].salaryExpectation.currency").value("CLP"))
                .andExpect(jsonPath("$[0].salaryExpectation.basis").value("NET"));
    }
}
