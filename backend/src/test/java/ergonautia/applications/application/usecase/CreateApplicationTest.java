package ergonautia.applications.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import ergonautia.applications.domain.ApplicationStatus;
import ergonautia.applications.domain.origin.Origin;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CreateApplicationTest {

    private final InMemoryApplicationRepository repository = new InMemoryApplicationRepository();
    private final CreateApplication createApplication = new CreateApplication(repository);

    @Test
    void createsAnInterestedApplicationFromAJobPosting() {
        UUID jobPostingId = UUID.randomUUID();

        createApplication.execute(jobPostingId, "Acme", "Backend Developer");

        assertThat(repository.saved).singleElement().satisfies(application -> {
            assertThat(application.status()).isEqualTo(ApplicationStatus.INTERESTED);
            assertThat(application.origin()).isEqualTo(Origin.jobPosting(jobPostingId));
            assertThat(application.company()).isEqualTo("Acme");
            assertThat(application.role()).isEqualTo("Backend Developer");
        });
    }

    @Test
    void createsOnlyOneApplicationPerJobPosting() {
        UUID jobPostingId = UUID.randomUUID();
        createApplication.execute(jobPostingId, "Acme", "Backend Developer");

        createApplication.execute(jobPostingId, "Acme", "Backend Developer");

        assertThat(repository.saved).hasSize(1);
    }
}
