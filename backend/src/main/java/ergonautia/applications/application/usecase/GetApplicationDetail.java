package ergonautia.applications.application.usecase;

import ergonautia.applications.application.exception.ApplicationNotFoundException;
import ergonautia.applications.application.port.out.ApplicationRepository;
import ergonautia.applications.application.readmodel.ApplicationDetail;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

/** Use case: query for the "application detail" read model. Plain Java: registered as a bean in infrastructure/config. */
@RequiredArgsConstructor
public class GetApplicationDetail {

    private final ApplicationRepository repository;

    public ApplicationDetail execute(UUID applicationId) {
        return repository.findById(applicationId)
                .map(ApplicationDetail::from)
                .orElseThrow(() -> new ApplicationNotFoundException(applicationId));
    }
}
