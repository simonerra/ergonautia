package ergonautia.applications.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ergonautia.applications.application.exception.ApplicationNotFoundException;
import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.ApplicationStatus;
import ergonautia.applications.domain.submission.Submission;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RegisterSubmissionTest {

    private final InMemoryApplicationRepository repository = new InMemoryApplicationRepository();
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-10T12:00:00Z"), ZoneOffset.UTC);
    private final RegisterSubmission registerSubmission = new RegisterSubmission(repository, clock);

    @Test
    void registersTheSubmissionOfAnExistingApplicationAndSavesIt() {
        Application application = Application.fromJobPosting(UUID.randomUUID(), "Acme", "Backend Developer");
        repository.save(application);

        registerSubmission.execute(application.id(), LocalDate.of(2026, 12, 9), "LinkedIn");

        Application saved = repository.findById(application.id()).orElseThrow();
        assertThat(saved.status()).isEqualTo(ApplicationStatus.SUBMITTED);
        assertThat(saved.submission()).isEqualTo(new Submission(LocalDate.of(2026, 12, 9), "LinkedIn"));
    }

    @Test
    void anUnknownApplicationIsNotFoundAndNothingIsSaved() {
        UUID unknownId = UUID.randomUUID();

        assertThatThrownBy(() -> registerSubmission.execute(unknownId, LocalDate.of(2026, 12, 9), "LinkedIn"))
                .isInstanceOf(ApplicationNotFoundException.class)
                .hasMessage("No existe la postulación " + unknownId);
        assertThat(repository.saved).isEmpty();
    }
}
