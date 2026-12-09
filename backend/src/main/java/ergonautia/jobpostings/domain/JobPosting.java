package ergonautia.jobpostings.domain;

import java.util.UUID;

/** Aggregate root of the Job Postings bounded context: a job posting the person is interested in. */
public final class JobPosting {

    private final UUID id;
    private final String company;
    private final String role;
    private final String url;
    private final String description;

    private JobPosting(UUID id, String company, String role, String url, String description) {
        this.id = id;
        this.company = company;
        this.role = role;
        this.url = url;
        this.description = description;
    }

    public static JobPosting ofInterest(String company, String role, String url, String description) {
        return new JobPosting(UUID.randomUUID(), required(company, "Falta la empresa"),
                required(role, "Falta el cargo"), validUrl(url), description);
    }

    private static String validUrl(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        String stripped = url.strip();
        if (!stripped.startsWith("http://") && !stripped.startsWith("https://")) {
            throw new IllegalArgumentException("El enlace no es válido");
        }
        return stripped;
    }

    private static String required(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.strip();
    }

    public UUID id() { return id; }
    public String company() { return company; }
    public String role() { return role; }
    public String url() { return url; }
    public String description() { return description; }
}
