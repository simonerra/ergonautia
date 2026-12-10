package ergonautia.applications.domain.submission;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class SubmissionTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 9);

    @Test
    void keepsTheDateAndTheChannelWithoutExtraSpaces() {
        Submission submission = new Submission(DATE, "  LinkedIn ");

        assertThat(submission.submittedOn()).isEqualTo(DATE);
        assertThat(submission.channel()).isEqualTo("LinkedIn");
    }

    @Test
    void rejectsAMissingChannel() {
        assertThatThrownBy(() -> new Submission(DATE, "  "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El canal es obligatorio");
        assertThatThrownBy(() -> new Submission(DATE, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El canal es obligatorio");
    }

    @Test
    void rejectsAMissingDate() {
        assertThatThrownBy(() -> new Submission(null, "LinkedIn"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Indica la fecha de envío");
    }
}
