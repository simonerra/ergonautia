package ergonautia.applications.domain;

public enum ApplicationStatus {
    INTERESTED,
    SUBMITTED,
    IN_PROGRESS,
    OFFER_RECEIVED,
    OFFER_ACCEPTED,
    HIRED,
    REJECTED,
    CANCELLED,
    WITHDRAWN,
    OFFER_DECLINED,
    CLOSED;

    public boolean isFinal() {
        return switch (this) {
            case HIRED, REJECTED, CANCELLED, WITHDRAWN, OFFER_DECLINED, CLOSED -> true;
            default -> false;
        };
    }
}
