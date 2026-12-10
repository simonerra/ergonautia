package ergonautia.applications.infrastructure.out.persistence;

import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.ApplicationStatus;
import ergonautia.applications.domain.origin.OriginType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Persistence model of an application. The domain model never sees it. */
@Entity
@Table(name = "application")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
class ApplicationJpaEntity {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "origin_type")
    private OriginType originType;

    @Column(name = "origin_id")
    private UUID originId;

    private String company;

    private String role;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    static ApplicationJpaEntity from(Application application) {
        return new ApplicationJpaEntity(application.id(), application.origin().type(), application.origin().id(),
                application.company(), application.role(), application.status(), null);
    }
}
