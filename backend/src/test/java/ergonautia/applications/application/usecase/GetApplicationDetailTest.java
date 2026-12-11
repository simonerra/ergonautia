package ergonautia.applications.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ergonautia.applications.application.exception.ApplicationNotFoundException;
import ergonautia.applications.application.readmodel.ApplicationDetail;
import ergonautia.applications.application.readmodel.ApplicationSummary.SalaryExpectationSummary;
import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.closing.ClosingReason;
import ergonautia.applications.domain.salary.Currency;
import ergonautia.applications.domain.salary.SalaryBasis;
import ergonautia.applications.domain.salary.SalaryExpectation;
import ergonautia.applications.domain.submission.Submission;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class GetApplicationDetailTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 11);

    private final InMemoryApplicationRepository repository = new InMemoryApplicationRepository();
    private final GetApplicationDetail getApplicationDetail = new GetApplicationDetail(repository);

    @Test
    void showsTheCompanyTheRoleAndTheStatusOfTheApplication() {
        Application application = Application.fromJobPosting(UUID.randomUUID(), "Acme", "Backend Developer");
        repository.save(application);

        ApplicationDetail detail = getApplicationDetail.execute(application.id());

        assertThat(detail.id()).isEqualTo(application.id().toString());
        assertThat(detail.company()).isEqualTo("Acme");
        assertThat(detail.role()).isEqualTo("Backend Developer");
        assertThat(detail.status()).isEqualTo("INTERESTED");
    }

    @Test
    void showsTheSubmissionAndTheSalaryExpectationOfASubmittedApplication() {
        Application application = Application.fromJobPosting(UUID.randomUUID(), "Acme", "Backend Developer");
        application.setSalaryExpectation(new SalaryExpectation(2_500_000L, Currency.CLP, SalaryBasis.NET));
        application.submit(new Submission(LocalDate.of(2026, 12, 9), "LinkedIn"), TODAY);
        repository.save(application);

        ApplicationDetail detail = getApplicationDetail.execute(application.id());

        assertThat(detail.status()).isEqualTo("SUBMITTED");
        assertThat(detail.submission())
                .isEqualTo(new ApplicationDetail.SubmissionSummary(LocalDate.of(2026, 12, 9), "LinkedIn"));
        assertThat(detail.salaryExpectation()).isEqualTo(new SalaryExpectationSummary(2_500_000L, "CLP", "NET"));
        assertThat(detail.closingReason()).isNull();
    }

    @Test
    void showsTheClosingReasonOfAClosedApplication() {
        Application application = Application.fromJobPosting(UUID.randomUUID(), "Acme", "Backend Developer");
        application.close(ClosingReason.NOT_INTERESTED);
        repository.save(application);

        ApplicationDetail detail = getApplicationDetail.execute(application.id());

        assertThat(detail.status()).isEqualTo("CLOSED");
        assertThat(detail.closingReason()).isEqualTo("NOT_INTERESTED");
    }

    @Test
    void whatTheApplicationDoesNotHaveTravelsAsNull() {
        Application application = Application.fromJobPosting(UUID.randomUUID(), "Acme", "Backend Developer");
        repository.save(application);

        ApplicationDetail detail = getApplicationDetail.execute(application.id());

        assertThat(detail.submission()).isNull();
        assertThat(detail.salaryExpectation()).isNull();
        assertThat(detail.closingReason()).isNull();
    }

    @Test
    void anUnknownApplicationIsNotFound() {
        assertThatThrownBy(() -> getApplicationDetail.execute(UUID.randomUUID()))
                .isInstanceOf(ApplicationNotFoundException.class);
    }
}
