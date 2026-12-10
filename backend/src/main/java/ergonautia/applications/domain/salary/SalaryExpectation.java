package ergonautia.applications.domain.salary;

/** Value object: the monthly salary the person asks for in an application. */
public record SalaryExpectation(long amount, Currency currency, SalaryBasis basis) {
}
