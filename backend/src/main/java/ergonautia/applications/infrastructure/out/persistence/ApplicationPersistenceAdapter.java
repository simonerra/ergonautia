package ergonautia.applications.infrastructure.out.persistence;

import ergonautia.applications.application.port.out.ApplicationRepository;
import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.origin.Origin;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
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
    public Optional<Application> findById(UUID id) {
        return repository.findById(id).map(ApplicationPersistenceAdapter::toDomain);
    }

    @Override
    public void save(Application application) {
        repository.save(ApplicationJpaEntity.from(application));
    }

    @Override
    public boolean existsByOrigin(Origin origin) {
        return repository.existsByOriginTypeAndOriginId(origin.type(), origin.id());
    }

    private static Application toDomain(ApplicationJpaEntity entity) {
        return Application.restore(entity.getId(), new Origin(entity.getOriginType(), entity.getOriginId()),
                entity.getCompany(), entity.getRole(), entity.getStatus(), entity.salaryExpectation(),
                entity.submission(), entity.getClosingReason());
    }
}
