package ergonautia.jobpostings.application.usecase;

import ergonautia.jobpostings.events.JobPostingMarkedOfInterest;
import ergonautia.jobpostings.application.port.out.DomainEventPublisher;
import ergonautia.jobpostings.application.port.out.JobPostingRepository;
import ergonautia.jobpostings.domain.JobPosting;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

/** Use case: mark a job posting of interest, which creates it. Plain Java: registered as a bean in infrastructure/config. */
@RequiredArgsConstructor
public class MarkJobPostingOfInterest {

    private final JobPostingRepository repository;
    private final DomainEventPublisher publisher;

    public UUID execute(String company, String role, String url, String description) {
        JobPosting posting = JobPosting.ofInterest(company, role, url, description);
        repository.save(posting);
        publisher.publish(new JobPostingMarkedOfInterest(posting.id(), posting.company(), posting.role()));
        return posting.id();
    }
}
