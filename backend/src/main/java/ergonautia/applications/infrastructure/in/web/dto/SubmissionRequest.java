package ergonautia.applications.infrastructure.in.web.dto;

import java.time.LocalDate;

/** Body of POST /api/applications/{id}/submission: what the form sends. */
public record SubmissionRequest(LocalDate submittedOn, String channel) {
}
