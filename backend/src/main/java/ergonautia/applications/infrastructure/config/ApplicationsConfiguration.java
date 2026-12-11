package ergonautia.applications.infrastructure.config;

import ergonautia.applications.application.port.out.ApplicationRepository;
import ergonautia.applications.application.usecase.CloseApplication;
import ergonautia.applications.application.usecase.CreateApplication;
import ergonautia.applications.application.usecase.GetApplicationDetail;
import ergonautia.applications.application.usecase.ListApplications;
import ergonautia.applications.application.usecase.RegisterSubmission;
import ergonautia.applications.application.usecase.SetSalaryExpectation;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires the framework-free use cases of the application layer as Spring beans. */
@Configuration
class ApplicationsConfiguration {

    @Bean
    ListApplications listApplications(ApplicationRepository repository) {
        return new ListApplications(repository);
    }

    @Bean
    GetApplicationDetail getApplicationDetail(ApplicationRepository repository) {
        return new GetApplicationDetail(repository);
    }

    @Bean
    CreateApplication createApplication(ApplicationRepository repository) {
        return new CreateApplication(repository);
    }

    @Bean
    SetSalaryExpectation setSalaryExpectation(ApplicationRepository repository) {
        return new SetSalaryExpectation(repository);
    }

    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    RegisterSubmission registerSubmission(ApplicationRepository repository, Clock clock) {
        return new RegisterSubmission(repository, clock);
    }

    @Bean
    CloseApplication closeApplication(ApplicationRepository repository) {
        return new CloseApplication(repository);
    }
}
