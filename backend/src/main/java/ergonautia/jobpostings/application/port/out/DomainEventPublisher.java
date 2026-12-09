package ergonautia.jobpostings.application.port.out;

/** Outbound port: publishes domain events to other modules. Implemented with Spring in infrastructure. */
public interface DomainEventPublisher {

    void publish(Object event);
}
