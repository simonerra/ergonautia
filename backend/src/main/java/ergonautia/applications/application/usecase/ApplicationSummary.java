package ergonautia.applications.application.usecase;

import ergonautia.applications.domain.Application;

/** One row of the "applications by status" read model. */
public record ApplicationSummary(String id, String company, String role, String status) {

    public static ApplicationSummary from(Application application) {
        return new ApplicationSummary(
                application.id().toString(),
                application.company(),
                application.role(),
                application.status().name());
    }
}
