package ergonautia.jobpostings.events;

/**
 * Every domain event of the Job Postings module. Sealed: the list of permitted events is the module's event
 * catalog, and the publisher port only accepts these.
 */
public sealed interface JobPostingEvent permits JobPostingMarkedOfInterest {
}
