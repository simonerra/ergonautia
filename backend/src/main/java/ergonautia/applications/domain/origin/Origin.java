package ergonautia.applications.domain.origin;

import java.util.Objects;
import java.util.UUID;

/**
 * Value object: where an application comes from. A job posting is a reference to another bounded context, so only
 * its id is kept, never its data or rules.
 */
public record Origin(OriginType type, UUID id) {

    public Origin {
        Objects.requireNonNull(type);
        Objects.requireNonNull(id);
    }

    public static Origin jobPosting(UUID jobPostingId) {
        return new Origin(OriginType.JOB_POSTING, jobPostingId);
    }
}
