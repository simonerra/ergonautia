package ergonautia.applications.domain.salary;

/** Value object: the monthly salary the person asks for in an application. */
public record SalaryExpectation(long amount, Currency currency, SalaryBasis basis) {

    public SalaryExpectation {
        if (amount <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero");
        }
        if (currency == null) {
            throw new IllegalArgumentException("Indica la moneda");
        }
        if (basis == null) {
            throw new IllegalArgumentException("Indica si el monto es bruto o líquido");
        }
    }
}
