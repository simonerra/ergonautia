package ergonautia.applications.infrastructure.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import ergonautia.TestcontainersConfiguration;
import ergonautia.applications.application.port.out.ApplicationRepository;
import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.closing.ClosingReason;
import ergonautia.applications.domain.submission.Submission;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;

/** The adapter stores the application in PostgreSQL and reads it back as it was. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Sql(statements = "TRUNCATE application, job_posting") // the ITs share one database: start each test empty
class ApplicationPersistenceAdapterIT {

    @Autowired
    ApplicationRepository repository;

    @Test
    void readsBackTheSubmissionDateAndChannelThatWereSaved() {
        Application application = Application.fromJobPosting(UUID.randomUUID(), "Acme", "Backend Developer");
        application.submit(new Submission(LocalDate.of(2026, 12, 9), "LinkedIn"), LocalDate.of(2026, 12, 10));

        repository.save(application);

        Submission stored = repository.findById(application.id()).orElseThrow().submission();
        assertThat(stored).isEqualTo(new Submission(LocalDate.of(2026, 12, 9), "LinkedIn"));
    }

    @Test
    void anApplicationNotSubmittedYetHasNoSubmission() {
        Application application = Application.fromJobPosting(UUID.randomUUID(), "Acme", "Backend Developer");

        repository.save(application);

        assertThat(repository.findById(application.id()).orElseThrow().submission()).isNull();
    }

    @Test
    void readsBackTheClosingReasonThatWasSaved() {
        Application application = Application.fromJobPosting(UUID.randomUUID(), "Acme", "Backend Developer");
        application.close(ClosingReason.NO_RESPONSE);

        repository.save(application);

        assertThat(repository.findById(application.id()).orElseThrow().closingReason())
                .isEqualTo(ClosingReason.NO_RESPONSE);
    }
}
