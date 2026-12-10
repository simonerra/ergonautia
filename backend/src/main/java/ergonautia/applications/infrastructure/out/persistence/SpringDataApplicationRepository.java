package ergonautia.applications.infrastructure.out.persistence;

import ergonautia.applications.domain.origin.OriginType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataApplicationRepository extends JpaRepository<ApplicationJpaEntity, UUID> {

    List<ApplicationJpaEntity> findAllByOrderByCreatedAtDesc();

    boolean existsByOriginTypeAndOriginId(OriginType originType, UUID originId);
}
