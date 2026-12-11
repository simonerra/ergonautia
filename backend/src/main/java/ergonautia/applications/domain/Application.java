package ergonautia.applications.domain;

import ergonautia.applications.domain.origin.Origin;
import ergonautia.applications.domain.salary.SalaryExpectation;
import ergonautia.applications.domain.submission.Submission;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** Aggregate root of the Applications bounded context. For now: identity, origin, job and status. */
public final class Application {

    private final UUID id;
    private final Origin origin;
    private final String company;
    private final String role;
    private ApplicationStatus status;
    private SalaryExpectation salaryExpectation;
    private Submission submission;

    private Application(UUID id, Origin origin, String company, String role, ApplicationStatus status,
            SalaryExpectation salaryExpectation, Submission submission) {
        this.id = Objects.requireNonNull(id);
        this.origin = Objects.requireNonNull(origin);
        this.company = requireText(company, "company");
        this.role = requireText(role, "role");
        this.status = Objects.requireNonNull(status);
        this.salaryExpectation = salaryExpectation;
        this.submission = submission;
    }

    /** A new application, born from a job posting of interest: it always starts interested. */
    public static Application fromJobPosting(UUID jobPostingId, String company, String role) {
        return new Application(UUID.randomUUID(), Origin.jobPosting(jobPostingId), company, role,
                ApplicationStatus.INTERESTED, null, null);
    }

    /** Rebuilds an existing application from storage. */
    public static Application restore(UUID id, Origin origin, String company, String role, ApplicationStatus status,
            SalaryExpectation salaryExpectation, Submission submission) {
        return new Application(id, origin, company, role, status, salaryExpectation, submission);
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value.strip();
    }

    /**
     * Defines what the person asks for in this application; a new expectation replaces the previous one.
     * A finished application accepts no more commands (R1).
     */
    public void setSalaryExpectation(SalaryExpectation salaryExpectation) {
        if (status.isFinal()) {
            throw new IllegalStateException("La postulación está terminada");
        }
        this.salaryExpectation = salaryExpectation;
    }

    /**
     * Registers that the application was sent: only once, from interested (R2), and never with a future date.
     * It changes the status and stores the submission together, or neither.
     */
    public void submit(Submission submission, LocalDate today) {
        if (this.status != ApplicationStatus.INTERESTED) {
            throw new IllegalStateException("La postulación ya fue enviada");
        }
        if (submission.submittedOn().isAfter(today)) {
            throw new IllegalArgumentException("La fecha de envío no puede ser futura");
        }
        this.submission = submission;
        this.status = ApplicationStatus.SUBMITTED;
    }

    public UUID id() { return id; }
    public Origin origin() { return origin; }
    public String company() { return company; }
    public String role() { return role; }
    public ApplicationStatus status() { return status; }
    public SalaryExpectation salaryExpectation() { return salaryExpectation; }
    public Submission submission() { return submission; }
}
