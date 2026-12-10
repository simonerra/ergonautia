package ergonautia.applications.application.usecase;

import ergonautia.applications.application.port.out.ApplicationRepository;
import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.origin.Origin;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Fake of the outbound port: keeps the applications in a list instead of a database. */
class InMemoryApplicationRepository implements ApplicationRepository {

    final List<Application> saved = new ArrayList<>();

    @Override
    public List<Application> findAll() {
        return List.copyOf(saved);
    }

    @Override
    public Optional<Application> findById(UUID id) {
        return saved.stream().filter(application -> application.id().equals(id)).findFirst();
    }

    @Override
    public void save(Application application) {
        saved.removeIf(existing -> existing.id().equals(application.id()));
        saved.add(application);
    }

    @Override
    public boolean existsByOrigin(Origin origin) {
        return saved.stream().anyMatch(application -> origin.equals(application.origin()));
    }
}
