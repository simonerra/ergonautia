package ergonautia.applications.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import ergonautia.applications.application.readmodel.ApplicationSummary;
import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.salary.Currency;
import ergonautia.applications.domain.salary.SalaryBasis;
import ergonautia.applications.domain.salary.SalaryExpectation;
import ergonautia.applications.application.readmodel.ApplicationDetail;
import ergonautia.applications.domain.submission.Submission;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ListApplicationsTest {

    private final InMemoryApplicationRepository repository = new InMemoryApplicationRepository();
    private final ListApplications listApplications = new ListApplications(repository);

    @Test
    void showsTheSalaryExpectationOfAnApplicationThatHasOne() {
        Application application = Application.fromJobPosting(UUID.randomUUID(), "Acme", "Backend Developer");
        application.setSalaryExpectation(new SalaryExpectation(2_500_000L, Currency.CLP, SalaryBasis.NET));
        repository.save(application);

        assertThat(listApplications.execute()).singleElement().satisfies(summary ->
                assertThat(summary.salaryExpectation())
                        .isEqualTo(new ApplicationSummary.SalaryExpectationSummary(2_500_000L, "CLP", "NET")));
    }

    @Test
    void showsNoSalaryExpectationWhenTheApplicationHasNone() {
        repository.save(Application.fromJobPosting(UUID.randomUUID(), "Acme", "Backend Developer"));

        assertThat(listApplications.execute()).singleElement().satisfies(summary ->
                assertThat(summary.salaryExpectation()).isNull());
    }

    @Test
    void showsTheSubmissionOfAnApplicationThatWasSent() {
        Application application = Application.fromJobPosting(UUID.randomUUID(), "Acme", "Backend Developer");
        application.submit(new Submission(LocalDate.of(2026, 12, 7), "LinkedIn"), LocalDate.of(2026, 12, 16));
        repository.save(application);

        assertThat(listApplications.execute()).singleElement().satisfies(summary ->
                assertThat(summary.submission())
                        .isEqualTo(new ApplicationDetail.SubmissionSummary(LocalDate.of(2026, 12, 7), "LinkedIn")));
    }

    @Test
    void showsNoSubmissionWhenTheApplicationWasNotSent() {
        repository.save(Application.fromJobPosting(UUID.randomUUID(), "Acme", "Backend Developer"));

        assertThat(listApplications.execute()).singleElement().satisfies(summary ->
                assertThat(summary.submission()).isNull());
    }
}
