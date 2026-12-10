package ergonautia.applications.application.usecase;

import ergonautia.applications.application.port.out.ApplicationRepository;
import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.origin.Origin;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

/** Use case: create the application of a job posting of interest. Plain Java: registered as a bean in infrastructure/config. */
@RequiredArgsConstructor
public class CreateApplication {

    private final ApplicationRepository repository;

    public void execute(UUID jobPostingId, String company, String role) {
        if (repository.existsByOrigin(Origin.jobPosting(jobPostingId))) {
            return; // R9: one application per job posting
        }
        repository.save(Application.fromJobPosting(jobPostingId, company, role));
    }
}
