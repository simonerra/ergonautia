package ergonautia.jobpostings.infrastructure.out.persistence;

import ergonautia.jobpostings.domain.JobPosting;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Persistence model of a job posting. The domain model never sees it. */
@Entity
@Table(name = "job_posting")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
class JobPostingJpaEntity {

    @Id
    private UUID id;

    private String company;

    private String role;

    private String url;

    private String description;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    static JobPostingJpaEntity from(JobPosting posting) {
        return new JobPostingJpaEntity(posting.id(), posting.company(), posting.role(), posting.url(),
                posting.description(), null);
    }
}
