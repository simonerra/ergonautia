package ergonautia.applications.domain;

import ergonautia.applications.domain.origin.Origin;
import ergonautia.applications.domain.salary.SalaryExpectation;
import java.util.Objects;
import java.util.UUID;

/** Aggregate root of the Applications bounded context. For now: identity, origin, job and status. */
public final class Application {

    private final UUID id;
    private final Origin origin;
    private final String company;
    private final String role;
    private final ApplicationStatus status;
    private SalaryExpectation salaryExpectation;

    private Application(UUID id, Origin origin, String company, String role, ApplicationStatus status,
            SalaryExpectation salaryExpectation) {
        this.id = Objects.requireNonNull(id);
        this.origin = Objects.requireNonNull(origin);
        this.company = requireText(company, "company");
        this.role = requireText(role, "role");
        this.status = Objects.requireNonNull(status);
        this.salaryExpectation = salaryExpectation;
    }

    /** A new application, born from a job posting of interest: it always starts interested. */
    public static Application fromJobPosting(UUID jobPostingId, String company, String role) {
        return new Application(UUID.randomUUID(), Origin.jobPosting(jobPostingId), company, role,
                ApplicationStatus.INTERESTED, null);
    }

    /** Rebuilds an existing application from storage. */
    public static Application restore(UUID id, Origin origin, String company, String role, ApplicationStatus status,
            SalaryExpectation salaryExpectation) {
        return new Application(id, origin, company, role, status, salaryExpectation);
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

    public UUID id() { return id; }
    public Origin origin() { return origin; }
    public String company() { return company; }
    public String role() { return role; }
    public ApplicationStatus status() { return status; }
    public SalaryExpectation salaryExpectation() { return salaryExpectation; }
}
