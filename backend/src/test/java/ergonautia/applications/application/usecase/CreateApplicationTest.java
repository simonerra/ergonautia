package ergonautia.applications.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import ergonautia.applications.application.port.out.ApplicationRepository;
import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.ApplicationStatus;
import ergonautia.applications.domain.Origin;
import java.util.ArrayList;
import java.util.List;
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

    /** Fake of the outbound port: keeps the applications in a list instead of a database. */
    static class InMemoryApplicationRepository implements ApplicationRepository {

        final List<Application> saved = new ArrayList<>();

        @Override
        public List<Application> findAll() {
            return List.copyOf(saved);
        }

        @Override
        public void save(Application application) {
            saved.add(application);
        }

        @Override
        public boolean existsByOrigin(Origin origin) {
            return saved.stream().anyMatch(application -> origin.equals(application.origin()));
        }
    }
}
