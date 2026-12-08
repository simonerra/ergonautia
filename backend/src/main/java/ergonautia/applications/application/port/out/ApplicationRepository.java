package ergonautia.applications.application.port.out;

import ergonautia.applications.domain.Application;
import java.util.List;

/** Outbound port: implemented by the persistence adapter in infrastructure. */
public interface ApplicationRepository {

    List<Application> findAll();
}
