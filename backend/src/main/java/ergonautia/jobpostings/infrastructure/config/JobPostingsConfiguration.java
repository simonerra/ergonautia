package ergonautia.jobpostings.infrastructure.config;

import ergonautia.jobpostings.application.port.out.DomainEventPublisher;
import ergonautia.jobpostings.application.port.out.JobPostingRepository;
import ergonautia.jobpostings.application.usecase.MarkJobPostingOfInterest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires the framework-free use cases of the application layer as Spring beans. */
@Configuration
class JobPostingsConfiguration {

    @Bean
    MarkJobPostingOfInterest markJobPostingOfInterest(JobPostingRepository repository, DomainEventPublisher publisher) {
        return new MarkJobPostingOfInterest(repository, publisher);
    }
}
