package ergonautia.applications.infrastructure.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ergonautia.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

/** Integration test: the whole slice, from HTTP to a throwaway PostgreSQL. Runs with Failsafe in `verify`. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Sql(statements = "TRUNCATE application, job_posting") // the ITs share one database: start each test empty
class ApplicationsApiIT {

    @Autowired
    MockMvc mvc;

    @Test
    void listsNoApplicationsOnAFreshDatabase() throws Exception {
        mvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}
