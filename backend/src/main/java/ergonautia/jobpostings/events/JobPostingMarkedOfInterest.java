package ergonautia.jobpostings.events;

import java.util.UUID;

/**
 * Domain event: a job posting was marked of interest. Lives in the {@code events} named interface, the module's
 * public API for Spring Modulith: other modules may depend on this record, but not on the domain or infrastructure.
 */
public record JobPostingMarkedOfInterest(UUID jobPostingId, String company, String role) implements JobPostingEvent {
}
