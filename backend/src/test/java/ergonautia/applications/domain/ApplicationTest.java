package ergonautia.applications.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ergonautia.applications.domain.origin.Origin;
import ergonautia.applications.domain.salary.Currency;
import ergonautia.applications.domain.salary.SalaryBasis;
import ergonautia.applications.domain.salary.SalaryExpectation;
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

    @Test
    void definesTheSalaryExpectationWithoutChangingItsStatus() {
        Application application = Application.fromJobPosting(jobPostingId, "Acme", "Backend Developer");
        SalaryExpectation expectation = new SalaryExpectation(2_500_000, Currency.CLP, SalaryBasis.NET);

        application.setSalaryExpectation(expectation);

        assertThat(application.salaryExpectation()).isEqualTo(expectation);
        assertThat(application.status()).isEqualTo(ApplicationStatus.INTERESTED);
    }

    @Test
    void aNewSalaryExpectationReplacesThePreviousOne() {
        Application application = Application.fromJobPosting(jobPostingId, "Acme", "Backend Developer");
        application.setSalaryExpectation(new SalaryExpectation(2_500_000, Currency.CLP, SalaryBasis.NET));
        SalaryExpectation newer = new SalaryExpectation(3_000, Currency.USD, SalaryBasis.GROSS);

        application.setSalaryExpectation(newer);

        assertThat(application.salaryExpectation()).isEqualTo(newer);
    }

    @Test
    void rejectsTheSalaryExpectationInAFinalStatus() {
        Application application = Application.restore(UUID.randomUUID(), Origin.jobPosting(jobPostingId), "Acme",
                "Backend Developer", ApplicationStatus.REJECTED, null);

        assertThatThrownBy(() -> application
                .setSalaryExpectation(new SalaryExpectation(2_500_000, Currency.CLP, SalaryBasis.NET)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("La postulación está terminada");
        assertThat(application.salaryExpectation()).isNull();
    }
}
