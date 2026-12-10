package ergonautia.applications.domain.submission;

import java.time.LocalDate;

/** The submission of an application: when and through which channel it was sent. */
public record Submission(LocalDate submittedOn, String channel) {

    public Submission {
        if (submittedOn == null) {
            throw new IllegalArgumentException("Indica la fecha de envío");
        }
        if (channel == null || channel.isBlank()) {
            throw new IllegalArgumentException("El canal es obligatorio");
        }
        channel = channel.strip();
    }
}
