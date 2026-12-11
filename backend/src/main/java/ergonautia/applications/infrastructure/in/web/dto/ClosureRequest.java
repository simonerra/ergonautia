package ergonautia.applications.infrastructure.in.web.dto;

import ergonautia.applications.domain.closing.ClosingReason;

/** Body of POST /api/applications/{id}/closure: what the form sends. */
public record ClosureRequest(ClosingReason reason) {
}
