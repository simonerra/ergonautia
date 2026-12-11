package ergonautia.applications.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ergonautia.applications.application.exception.ApplicationNotFoundException;
import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.ApplicationStatus;
import ergonautia.applications.domain.closing.ClosingReason;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CloseApplicationTest {

    private final InMemoryApplicationRepository repository = new InMemoryApplicationRepository();
    private final CloseApplication closeApplication = new CloseApplication(repository);

    @Test
    void closesAnExistingApplicationAndSavesIt() {
        Application application = Application.fromJobPosting(UUID.randomUUID(), "Acme", "Backend Developer");
        repository.save(application);

        closeApplication.execute(application.id(), ClosingReason.NOT_INTERESTED);

        Application saved = repository.findById(application.id()).orElseThrow();
        assertThat(saved.status()).isEqualTo(ApplicationStatus.CLOSED);
        assertThat(saved.closingReason()).isEqualTo(ClosingReason.NOT_INTERESTED);
    }

    @Test
    void anUnknownApplicationIsNotFoundAndNothingIsSaved() {
        UUID unknownId = UUID.randomUUID();

        assertThatThrownBy(() -> closeApplication.execute(unknownId, ClosingReason.NO_RESPONSE))
                .isInstanceOf(ApplicationNotFoundException.class)
                .hasMessage("No existe la postulación " + unknownId);
        assertThat(repository.saved).isEmpty();
    }
}
