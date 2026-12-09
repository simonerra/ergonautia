package ergonautia.applications.domain;

import java.util.Objects;
import java.util.UUID;

/** Aggregate root of the Applications bounded context. For now: identity, origin, job and status. */
public final class Application {

    private final UUID id;
    private final Origin origin;
    private final String company;
    private final String role;
    private final ApplicationStatus status;

    private Application(UUID id, Origin origin, String company, String role, ApplicationStatus status) {
        this.id = Objects.requireNonNull(id);
        this.origin = origin;
        this.company = requireText(company, "company");
        this.role = requireText(role, "role");
        this.status = Objects.requireNonNull(status);
    }

    /** A new application, born from a job posting of interest: it always starts interested. */
    public static Application fromJobPosting(UUID jobPostingId, String company, String role) {
        return new Application(UUID.randomUUID(), Origin.jobPosting(jobPostingId), company, role,
                ApplicationStatus.INTERESTED);
    }

    /** Rebuilds an existing application from storage. The origin is not stored yet: task 6.1 adds it. */
    public static Application restore(UUID id, String company, String role, ApplicationStatus status) {
        return new Application(id, null, company, role, status);
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value.strip();
    }

    public UUID id() { return id; }
    public Origin origin() { return origin; }
    public String company() { return company; }
    public String role() { return role; }
    public ApplicationStatus status() { return status; }
}
