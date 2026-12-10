package ergonautia.applications.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ergonautia.applications.domain.origin.Origin;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ApplicationTest {

    private final UUID jobPostingId = UUID.randomUUID();

    @Test
    void startsInterestedWithItsJobPostingAsOrigin() {
        Application application = Application.fromJobPosting(jobPostingId, "Acme", "Backend Developer");

        assertThat(application.status()).isEqualTo(ApplicationStatus.INTERESTED);
        assertThat(application.status().isFinal()).isFalse();
        assertThat(application.origin()).isEqualTo(Origin.jobPosting(jobPostingId));
        assertThat(application.company()).isEqualTo("Acme");
        assertThat(application.role()).isEqualTo("Backend Developer");
    }

    @Test
    void requiresCompanyAndRole() {
        assertThatThrownBy(() -> Application.fromJobPosting(jobPostingId, " ", "Backend Developer"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void requiresTheJobPostingId() {
        assertThatThrownBy(() -> Application.fromJobPosting(null, "Acme", "Backend Developer"))
                .isInstanceOf(NullPointerException.class);
    }
}
