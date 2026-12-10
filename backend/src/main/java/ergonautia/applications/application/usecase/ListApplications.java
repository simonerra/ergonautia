package ergonautia.applications.application.usecase;

import ergonautia.applications.application.port.out.ApplicationRepository;
import ergonautia.applications.application.readmodel.ApplicationSummary;
import java.util.List;
import lombok.RequiredArgsConstructor;

/** Use case: query for the "applications by status" read model. Plain Java: registered as a bean in infrastructure/config. */
@RequiredArgsConstructor
public class ListApplications {

    private final ApplicationRepository repository;

    public List<ApplicationSummary> execute() {
        return repository.findAll().stream().map(ApplicationSummary::from).toList();
    }
}
