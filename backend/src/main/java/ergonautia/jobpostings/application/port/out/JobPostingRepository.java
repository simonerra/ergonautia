package ergonautia.jobpostings.application.port.out;

import ergonautia.jobpostings.domain.JobPosting;

/** Outbound port: implemented by the persistence adapter in infrastructure. */
public interface JobPostingRepository {

    void save(JobPosting posting);
}
