package ergonautia.applications.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ApplicationTest {

    @Test
    void startsInterested() {
        Application application = Application.interestedIn("Acme", "Backend Developer");

        assertThat(application.status()).isEqualTo(ApplicationStatus.INTERESTED);
        assertThat(application.status().isFinal()).isFalse();
    }

    @Test
    void requiresCompanyAndRole() {
        assertThatThrownBy(() -> Application.interestedIn(" ", "Backend Developer"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
