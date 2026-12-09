package ergonautia.applications.infrastructure.out.persistence;

import ergonautia.applications.application.port.out.ApplicationRepository;
import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.Origin;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Outbound adapter: implements the repository port with Spring Data JPA and maps to the domain model. */
@Component
@RequiredArgsConstructor
class ApplicationPersistenceAdapter implements ApplicationRepository {

    private final SpringDataApplicationRepository repository;

    @Override
    public List<Application> findAll() {
        return repository.findAllByOrderByCreatedAtDesc().stream().map(ApplicationPersistenceAdapter::toDomain).toList();
    }

    @Override
    public void save(Application application) {
        throw new UnsupportedOperationException("Not yet: task 6.1 adds the origin columns");
    }

    @Override
    public boolean existsByOrigin(Origin origin) {
        throw new UnsupportedOperationException("Not yet: task 6.1 adds the origin columns");
    }

    private static Application toDomain(ApplicationJpaEntity entity) {
        return Application.restore(entity.getId(), entity.getCompany(), entity.getRole(), entity.getStatus());
    }
}
