package ergonautia.applications.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ergonautia.applications.domain.closing.ClosingReason;
import ergonautia.applications.domain.origin.Origin;
import ergonautia.applications.domain.salary.Currency;
import ergonautia.applications.domain.salary.SalaryBasis;
import ergonautia.applications.domain.salary.SalaryExpectation;
import ergonautia.applications.domain.submission.Submission;
import java.time.LocalDate;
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
                "Backend Developer", ApplicationStatus.REJECTED, null, null, null);

        assertThatThrownBy(() -> application
                .setSalaryExpectation(new SalaryExpectation(2_500_000, Currency.CLP, SalaryBasis.NET)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("La postulación está terminada");
        assertThat(application.salaryExpectation()).isNull();
    }

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 10);

    @Test
    void submitMovesAnInterestedApplicationToSubmittedWithItsSubmission() {
        Application application = Application.fromJobPosting(jobPostingId, "Acme", "Backend Developer");
        Submission submission = new Submission(LocalDate.of(2026, 12, 9), "LinkedIn");

        application.submit(submission, TODAY);

        assertThat(application.status()).isEqualTo(ApplicationStatus.SUBMITTED);
        assertThat(application.submission()).isEqualTo(submission);
    }

    @Test
    void submitAcceptsAPastDateAndToday() {
        Application past = Application.fromJobPosting(jobPostingId, "Acme", "Backend Developer");
        Application today = Application.fromJobPosting(jobPostingId, "Acme", "Backend Developer");

        past.submit(new Submission(LocalDate.of(2026, 12, 1), "LinkedIn"), TODAY);
        today.submit(new Submission(TODAY, "LinkedIn"), TODAY);

        assertThat(past.status()).isEqualTo(ApplicationStatus.SUBMITTED);
        assertThat(today.status()).isEqualTo(ApplicationStatus.SUBMITTED);
    }

    @Test
    void submitRejectsAFutureDateAndTheApplicationStaysTheSame() {
        Application application = Application.fromJobPosting(jobPostingId, "Acme", "Backend Developer");

        assertThatThrownBy(() -> application.submit(new Submission(LocalDate.of(2026, 12, 11), "LinkedIn"), TODAY))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("La fecha de envío no puede ser futura");
        assertThat(application.status()).isEqualTo(ApplicationStatus.INTERESTED);
        assertThat(application.submission()).isNull();
    }

    @Test
    void aSecondSubmissionIsRejectedAndTheFirstOneStays() {
        Application application = Application.fromJobPosting(jobPostingId, "Acme", "Backend Developer");
        Submission first = new Submission(LocalDate.of(2026, 12, 9), "LinkedIn");
        application.submit(first, TODAY);

        assertThatThrownBy(() -> application.submit(new Submission(TODAY, "Correo"), TODAY))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("La postulación ya fue enviada");
        assertThat(application.submission()).isEqualTo(first);
        assertThat(application.status()).isEqualTo(ApplicationStatus.SUBMITTED);
    }

    @Test
    void closeMovesAnInterestedApplicationToClosedWithItsReason() {
        Application application = Application.fromJobPosting(jobPostingId, "Acme", "Backend Developer");

        application.close(ClosingReason.NOT_INTERESTED);

        assertThat(application.status()).isEqualTo(ApplicationStatus.CLOSED);
        assertThat(application.closingReason()).isEqualTo(ClosingReason.NOT_INTERESTED);
    }

    @Test
    void closeMovesASubmittedApplicationToClosedAndKeepsItsSubmission() {
        Application application = Application.fromJobPosting(jobPostingId, "Acme", "Backend Developer");
        Submission submission = new Submission(LocalDate.of(2026, 12, 9), "LinkedIn");
        application.submit(submission, TODAY);

        application.close(ClosingReason.NO_RESPONSE);

        assertThat(application.status()).isEqualTo(ApplicationStatus.CLOSED);
        assertThat(application.closingReason()).isEqualTo(ClosingReason.NO_RESPONSE);
        assertThat(application.submission()).isEqualTo(submission);
    }

    @Test
    void closeRequiresAReasonAndTheApplicationStaysTheSame() {
        Application application = Application.fromJobPosting(jobPostingId, "Acme", "Backend Developer");

        assertThatThrownBy(() -> application.close(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Indica el motivo de cierre");
        assertThat(application.status()).isEqualTo(ApplicationStatus.INTERESTED);
        assertThat(application.closingReason()).isNull();
    }

    @Test
    void aClosedApplicationCannotBeClosedAgainAndKeepsItsReason() {
        Application application = Application.fromJobPosting(jobPostingId, "Acme", "Backend Developer");
        application.close(ClosingReason.NO_RESPONSE);

        assertThatThrownBy(() -> application.close(ClosingReason.NOT_INTERESTED))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("La postulación está terminada");
        assertThat(application.closingReason()).isEqualTo(ClosingReason.NO_RESPONSE);
    }

    @Test
    void aRejectedApplicationCannotBeClosed() {
        Application application = Application.restore(UUID.randomUUID(), Origin.jobPosting(jobPostingId), "Acme",
                "Backend Developer", ApplicationStatus.REJECTED, null, null, null);

        assertThatThrownBy(() -> application.close(ClosingReason.NO_RESPONSE))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("La postulación está terminada");
        assertThat(application.status()).isEqualTo(ApplicationStatus.REJECTED);
    }

    @Test
    void anApplicationInProgressCannotBeClosed() {
        Application application = Application.restore(UUID.randomUUID(), Origin.jobPosting(jobPostingId), "Acme",
                "Backend Developer", ApplicationStatus.IN_PROGRESS, null, null, null);

        assertThatThrownBy(() -> application.close(ClosingReason.NOT_INTERESTED))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Solo se puede cerrar una postulación interesada o enviada");
        assertThat(application.status()).isEqualTo(ApplicationStatus.IN_PROGRESS);
        assertThat(application.closingReason()).isNull();
    }
}
