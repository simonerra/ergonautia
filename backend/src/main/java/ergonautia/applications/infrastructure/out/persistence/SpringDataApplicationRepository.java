package ergonautia.applications.infrastructure.out.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataApplicationRepository extends JpaRepository<ApplicationJpaEntity, UUID> {

    List<ApplicationJpaEntity> findAllByOrderByCreatedAtDesc();
}
