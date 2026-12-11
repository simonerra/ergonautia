package ergonautia.applications.application.usecase;

import ergonautia.applications.application.exception.ApplicationNotFoundException;
import ergonautia.applications.application.port.out.ApplicationRepository;
import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.closing.ClosingReason;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

/** Use case: close an application with its reason. Plain Java: registered as a bean in infrastructure/config. */
@RequiredArgsConstructor
public class CloseApplication {

    private final ApplicationRepository repository;

    public void execute(UUID applicationId, ClosingReason reason) {
        Application application = repository.findById(applicationId).orElseThrow(() -> new ApplicationNotFoundException(applicationId));
        application.close(reason);
        repository.save(application);
    }
}
