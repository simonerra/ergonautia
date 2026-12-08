package ergonautia.applications.domain;

import java.util.Objects;
import java.util.UUID;

/** Aggregate root of the Applications bounded context. Walking skeleton: only identity, job and status. */
public final class Application {

    private final UUID id;
    private final String company;
    private final String role;
    private final ApplicationStatus status;

    private Application(UUID id, String company, String role, ApplicationStatus status) {
        this.id = Objects.requireNonNull(id);
        this.company = requireText(company, "company");
        this.role = requireText(role, "role");
        this.status = Objects.requireNonNull(status);
    }

    public static Application interestedIn(String company, String role) {
        return new Application(UUID.randomUUID(), company, role, ApplicationStatus.INTERESTED);
    }

    public static Application restore(UUID id, String company, String role, ApplicationStatus status) {
        return new Application(id, company, role, status);
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value.strip();
    }

    public UUID id() { return id; }
    public String company() { return company; }
    public String role() { return role; }
    public ApplicationStatus status() { return status; }
}
