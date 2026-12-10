package ergonautia.applications.application.port.out;

import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.origin.Origin;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Outbound port: implemented by the persistence adapter in infrastructure. */
public interface ApplicationRepository {

    List<Application> findAll();

    Optional<Application> findById(UUID id);

    void save(Application application);

    boolean existsByOrigin(Origin origin);
}
