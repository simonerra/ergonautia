package ergonautia.jobpostings.application.port.out;

import ergonautia.jobpostings.events.JobPostingEvent;

/** Outbound port: publishes domain events to other modules. Implemented with Spring in infrastructure. */
public interface DomainEventPublisher {

    void publish(JobPostingEvent event);
}
