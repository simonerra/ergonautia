package ergonautia.applications.domain.origin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class OriginTest {

    @Test
    void pointsToTheJobPostingItComesFrom() {
        UUID jobPostingId = UUID.randomUUID();

        Origin origin = Origin.jobPosting(jobPostingId);

        assertThat(origin.type()).isEqualTo(OriginType.JOB_POSTING);
        assertThat(origin.id()).isEqualTo(jobPostingId);
    }

    @Test
    void twoOriginsWithTheSameTypeAndIdAreEqual() {
        UUID jobPostingId = UUID.randomUUID();

        assertThat(Origin.jobPosting(jobPostingId)).isEqualTo(Origin.jobPosting(jobPostingId));
    }

    @Test
    void requiresAnId() {
        assertThatThrownBy(() -> Origin.jobPosting(null)).isInstanceOf(NullPointerException.class);
    }
}
