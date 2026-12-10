package ergonautia.applications.application.usecase;

import ergonautia.applications.application.exception.ApplicationNotFoundException;
import ergonautia.applications.application.port.out.ApplicationRepository;
import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.salary.Currency;
import ergonautia.applications.domain.salary.SalaryBasis;
import ergonautia.applications.domain.salary.SalaryExpectation;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

/** Use case: define the salary expectation of an application. Plain Java: registered as a bean in infrastructure/config. */
@RequiredArgsConstructor
public class SetSalaryExpectation {

    private final ApplicationRepository repository;

    public void execute(UUID applicationId, long amount, Currency currency, SalaryBasis basis) {
        Application application = repository.findById(applicationId).orElseThrow(() -> new ApplicationNotFoundException(applicationId));
        application.setSalaryExpectation(new SalaryExpectation(amount, currency, basis));
        repository.save(application);
    }
}
