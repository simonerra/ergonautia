package ergonautia.applications.application.port.out;

import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.Origin;
import java.util.List;

/** Outbound port: implemented by the persistence adapter in infrastructure. */
public interface ApplicationRepository {

    List<Application> findAll();

    void save(Application application);

    boolean existsByOrigin(Origin origin);
}
