package ergonautia.applications.infrastructure.in.events;

import ergonautia.applications.application.usecase.CreateApplication;
import ergonautia.jobpostings.events.JobPostingMarkedOfInterest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Inbound adapter: listens to the Job Postings module. Policy of the big picture: when a job posting is marked of
 * interest, its application is created. Synchronous, in the same transaction (design, decision 3).
 */
@Component
@RequiredArgsConstructor
class JobPostingMarkedOfInterestListener {

    private final CreateApplication createApplication;

    @EventListener
    void on(JobPostingMarkedOfInterest event) {
        createApplication.execute(event.jobPostingId(), event.company(), event.role());
    }
}
