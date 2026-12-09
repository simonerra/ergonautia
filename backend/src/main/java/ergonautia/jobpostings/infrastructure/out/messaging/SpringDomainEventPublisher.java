package ergonautia.jobpostings.infrastructure.out.messaging;

import ergonautia.jobpostings.application.port.out.DomainEventPublisher;
import ergonautia.jobpostings.events.JobPostingEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/** Outbound adapter: publishes domain events as Spring application events, which other modules listen to. */
@Component
@RequiredArgsConstructor
class SpringDomainEventPublisher implements DomainEventPublisher {

    private final ApplicationEventPublisher publisher;

    @Override
    public void publish(JobPostingEvent event) {
        publisher.publishEvent(event);
    }
}
