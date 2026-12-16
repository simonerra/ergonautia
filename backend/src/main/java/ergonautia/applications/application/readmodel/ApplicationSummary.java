package ergonautia.applications.application.readmodel;

import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.salary.SalaryExpectation;

/** One row of the "applications by status" read model. */
public record ApplicationSummary(String id, String company, String role, String status,
                                 SalaryExpectationSummary salaryExpectation,
                                 ApplicationDetail.SubmissionSummary submission) {

    public static ApplicationSummary from(Application application) {
        return new ApplicationSummary(
                application.id().toString(),
                application.company(),
                application.role(),
                application.status().name(),
                SalaryExpectationSummary.from(application.salaryExpectation()),
                ApplicationDetail.SubmissionSummary.from(application.submission()));
    }

    /** What the person asks for, as the list shows it. */
    public record SalaryExpectationSummary(long amount, String currency, String basis) {

        static SalaryExpectationSummary from(SalaryExpectation expectation) {
            if (expectation == null) {
                return null;
            }
            return new SalaryExpectationSummary(
                    expectation.amount(), expectation.currency().name(), expectation.basis().name());
        }
    }
}
