package ergonautia.applications.domain.submission;

import java.time.LocalDate;

/** The submission of an application: when and through which channel it was sent. */
public record Submission(LocalDate submittedOn, String channel) {
}
