package ergonautia.applications.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import ergonautia.applications.domain.Application;
import ergonautia.applications.domain.salary.Currency;
import ergonautia.applications.domain.salary.SalaryBasis;
import ergonautia.applications.domain.salary.SalaryExpectation;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SetSalaryExpectationTest {

    private final InMemoryApplicationRepository repository = new InMemoryApplicationRepository();
    private final SetSalaryExpectation setSalaryExpectation = new SetSalaryExpectation(repository);

    @Test
    void definesTheSalaryExpectationOfAnExistingApplicationAndSavesIt() {
        Application application = Application.fromJobPosting(UUID.randomUUID(), "Acme", "Backend Developer");
        repository.save(application);

        setSalaryExpectation.execute(application.id(), 2_500_000L, Currency.CLP, SalaryBasis.NET);

        assertThat(repository.findById(application.id())).get()
                .extracting(Application::salaryExpectation)
                .isEqualTo(new SalaryExpectation(2_500_000L, Currency.CLP, SalaryBasis.NET));
    }
}
