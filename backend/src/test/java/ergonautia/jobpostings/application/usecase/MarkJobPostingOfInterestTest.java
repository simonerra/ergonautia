package ergonautia.jobpostings.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ergonautia.jobpostings.events.JobPostingEvent;
import ergonautia.jobpostings.events.JobPostingMarkedOfInterest;
import ergonautia.jobpostings.application.port.out.DomainEventPublisher;
import ergonautia.jobpostings.application.port.out.JobPostingRepository;
import ergonautia.jobpostings.domain.JobPosting;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MarkJobPostingOfInterestTest {

    private final InMemoryJobPostingRepository repository = new InMemoryJobPostingRepository();
    private final RecordingEventPublisher publisher = new RecordingEventPublisher();
    private final MarkJobPostingOfInterest markJobPostingOfInterest = new MarkJobPostingOfInterest(repository, publisher);

    @Test
    void savesThePostingAndPublishesTheEvent() {
        UUID id = markJobPostingOfInterest.execute("Acme", "Backend Developer", "https://acme.com/empleos/42",
                "Buscamos backend con Java");

        assertThat(repository.saved).singleElement().satisfies(posting -> {
            assertThat(posting.id()).isEqualTo(id);
            assertThat(posting.company()).isEqualTo("Acme");
        });
        assertThat(publisher.events).containsExactly(new JobPostingMarkedOfInterest(id, "Acme", "Backend Developer"));
    }

    @Test
    void savesAndPublishesNothingWhenThePostingIsInvalid() {
        assertThatThrownBy(() -> markJobPostingOfInterest.execute("Acme", " ", null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Falta el cargo");

        assertThat(repository.saved).isEmpty();
        assertThat(publisher.events).isEmpty();
    }

    /** Fake of the outbound port: keeps the postings in a list instead of a database. */
    static class InMemoryJobPostingRepository implements JobPostingRepository {

        final List<JobPosting> saved = new ArrayList<>();

        @Override
        public void save(JobPosting posting) {
            saved.add(posting);
        }
    }

    /** Fake of the outbound port: records the events instead of sending them. */
    static class RecordingEventPublisher implements DomainEventPublisher {

        final List<JobPostingEvent> events = new ArrayList<>();

        @Override
        public void publish(JobPostingEvent event) {
            events.add(event);
        }
    }
}
