package ergonautia.applications.infrastructure.out.persistence;

import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.ApplicationStatus;
import ergonautia.applications.domain.origin.OriginType;
import ergonautia.applications.domain.salary.Currency;
import ergonautia.applications.domain.salary.SalaryBasis;
import ergonautia.applications.domain.salary.SalaryExpectation;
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

    @Column(name = "salary_amount")
    private Long salaryAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "salary_currency")
    private Currency salaryCurrency;

    @Enumerated(EnumType.STRING)
    @Column(name = "salary_basis")
    private SalaryBasis salaryBasis;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    static ApplicationJpaEntity from(Application application) {
        SalaryExpectation expectation = application.salaryExpectation();
        return new ApplicationJpaEntity(application.id(), application.origin().type(), application.origin().id(),
                application.company(), application.role(), application.status(),
                expectation == null ? null : expectation.amount(),
                expectation == null ? null : expectation.currency(),
                expectation == null ? null : expectation.basis(), null);
    }

    /** The stored expectation, or null when the person has not defined one. */
    SalaryExpectation salaryExpectation() {
        if (salaryAmount == null) {
            return null;
        }
        return new SalaryExpectation(salaryAmount, salaryCurrency, salaryBasis);
    }
}
