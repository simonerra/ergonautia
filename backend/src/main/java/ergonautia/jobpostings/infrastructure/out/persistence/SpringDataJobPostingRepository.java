package ergonautia.jobpostings.infrastructure.out.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataJobPostingRepository extends JpaRepository<JobPostingJpaEntity, UUID> {
}
