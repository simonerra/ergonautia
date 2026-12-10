package ergonautia.applications.application.usecase;

import ergonautia.applications.application.exception.ApplicationNotFoundException;
import ergonautia.applications.application.port.out.ApplicationRepository;
import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.submission.Submission;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

/** Use case: register the submission of an application. Plain Java: registered as a bean in infrastructure/config. */
@RequiredArgsConstructor
public class RegisterSubmission {

    private final ApplicationRepository repository;
    private final Clock clock;

    public void execute(UUID applicationId, LocalDate submittedOn, String channel) {
        Application application = repository.findById(applicationId).orElseThrow(() -> new ApplicationNotFoundException(applicationId));
        application.submit(new Submission(submittedOn, channel), LocalDate.now(clock));
        repository.save(application);
    }
}
