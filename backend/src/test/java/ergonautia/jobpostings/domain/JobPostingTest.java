package ergonautia.jobpostings.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class JobPostingTest {

    @Test
    void createsAPostingOfInterestWithAllItsData() {
        JobPosting posting = JobPosting.ofInterest("Acme", "Backend Developer", "https://acme.com/empleos/42",
                "Buscamos backend con Java");

        assertThat(posting.id()).isNotNull();
        assertThat(posting.company()).isEqualTo("Acme");
        assertThat(posting.role()).isEqualTo("Backend Developer");
        assertThat(posting.url()).isEqualTo("https://acme.com/empleos/42");
        assertThat(posting.description()).isEqualTo("Buscamos backend con Java");
    }

    @Test
    void createsAPostingOfInterestWithoutUrlOrDescription() {
        JobPosting posting = JobPosting.ofInterest("Acme", "Backend Developer", null, null);

        assertThat(posting.company()).isEqualTo("Acme");
        assertThat(posting.role()).isEqualTo("Backend Developer");
        assertThat(posting.url()).isNull();
        assertThat(posting.description()).isNull();
    }

    @Test
    void stripsExtraSpacesFromCompanyAndRole() {
        JobPosting posting = JobPosting.ofInterest("  Acme  ", " Backend Developer ", null, null);

        assertThat(posting.company()).isEqualTo("Acme");
        assertThat(posting.role()).isEqualTo("Backend Developer");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rejectsAPostingWithoutCompany(String company) {
        assertThatThrownBy(() -> JobPosting.ofInterest(company, "Backend Developer", null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Falta la empresa");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rejectsAPostingWithoutRole(String role) {
        assertThatThrownBy(() -> JobPosting.ofInterest("Acme", role, null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Falta el cargo");
    }

    @ParameterizedTest
    @ValueSource(strings = {"acme empleos", "ftp://acme.com/empleos/42"})
    void rejectsAnInvalidUrl(String url) {
        assertThatThrownBy(() -> JobPosting.ofInterest("Acme", "Backend Developer", url, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El enlace no es válido");
    }

    @Test
    void acceptsAnHttpUrl() {
        JobPosting posting = JobPosting.ofInterest("Acme", "Backend Developer", "http://acme.com/empleos/42", null);

        assertThat(posting.url()).isEqualTo("http://acme.com/empleos/42");
    }

    @Test
    void treatsABlankUrlAsMissing() {
        JobPosting posting = JobPosting.ofInterest("Acme", "Backend Developer", "   ", null);

        assertThat(posting.url()).isNull();
    }
}
