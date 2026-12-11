package ergonautia.applications.application.readmodel;

import ergonautia.applications.application.readmodel.ApplicationSummary.SalaryExpectationSummary;
import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.submission.Submission;
import java.time.LocalDate;

/** The "application detail" read model: the current data of one application. What is missing travels as null. */
public record ApplicationDetail(String id, String company, String role, String status,
                                SalaryExpectationSummary salaryExpectation, SubmissionSummary submission,
                                String closingReason) {

    public static ApplicationDetail from(Application application) {
        return new ApplicationDetail(
                application.id().toString(),
                application.company(),
                application.role(),
                application.status().name(),
                SalaryExpectationSummary.from(application.salaryExpectation()),
                SubmissionSummary.from(application.submission()),
                application.closingReason() == null ? null : application.closingReason().name());
    }

    /** When and through which channel the application was sent, as the detail shows it. */
    public record SubmissionSummary(LocalDate submittedOn, String channel) {

        static SubmissionSummary from(Submission submission) {
            if (submission == null) {
                return null;
            }
            return new SubmissionSummary(submission.submittedOn(), submission.channel());
        }
    }
}
