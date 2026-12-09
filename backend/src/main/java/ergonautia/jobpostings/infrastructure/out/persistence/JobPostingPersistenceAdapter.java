package ergonautia.jobpostings.infrastructure.out.persistence;

import ergonautia.jobpostings.application.port.out.JobPostingRepository;
import ergonautia.jobpostings.domain.JobPosting;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Outbound adapter: implements the repository port with Spring Data JPA, mapping from the domain model. */
@Component
@RequiredArgsConstructor
class JobPostingPersistenceAdapter implements JobPostingRepository {

    private final SpringDataJobPostingRepository repository;

    @Override
    public void save(JobPosting posting) {
        repository.save(JobPostingJpaEntity.from(posting));
    }
}
