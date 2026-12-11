package ergonautia.applications.infrastructure.out.persistence;

import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.ApplicationStatus;
import ergonautia.applications.domain.closing.ClosingReason;
import ergonautia.applications.domain.origin.OriginType;
import ergonautia.applications.domain.salary.Currency;
import ergonautia.applications.domain.salary.SalaryBasis;
import ergonautia.applications.domain.salary.SalaryExpectation;
import ergonautia.applications.domain.submission.Submission;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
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

    @Column(name = "submitted_on")
    private LocalDate submittedOn;

    @Column(name = "submission_channel")
    private String submissionChannel;

    @Enumerated(EnumType.STRING)
    @Column(name = "closing_reason")
    private ClosingReason closingReason;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    static ApplicationJpaEntity from(Application application) {
        SalaryExpectation expectation = application.salaryExpectation();
        Submission submission = application.submission();
        return new ApplicationJpaEntity(application.id(), application.origin().type(), application.origin().id(),
                application.company(), application.role(), application.status(),
                expectation == null ? null : expectation.amount(),
                expectation == null ? null : expectation.currency(),
                expectation == null ? null : expectation.basis(),
                submission == null ? null : submission.submittedOn(),
                submission == null ? null : submission.channel(), application.closingReason(), null);
    }

    /** The stored expectation, or null when the person has not defined one. */
    SalaryExpectation salaryExpectation() {
        if (salaryAmount == null) {
            return null;
        }
        return new SalaryExpectation(salaryAmount, salaryCurrency, salaryBasis);
    }

    /** The stored submission, or null when the application has not been submitted. */
    Submission submission() {
        if (submittedOn == null) {
            return null;
        }
        return new Submission(submittedOn, submissionChannel);
    }
}
