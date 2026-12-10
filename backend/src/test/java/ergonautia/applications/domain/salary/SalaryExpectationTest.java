package ergonautia.applications.domain.salary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class SalaryExpectationTest {

    @Test
    void keepsTheAmountCurrencyAndBasis() {
        SalaryExpectation expectation = new SalaryExpectation(2_500_000, Currency.CLP, SalaryBasis.NET);

        assertThat(expectation.amount()).isEqualTo(2_500_000);
        assertThat(expectation.currency()).isEqualTo(Currency.CLP);
        assertThat(expectation.basis()).isEqualTo(SalaryBasis.NET);
    }

    @Test
    void rejectsAZeroAmount() {
        assertThatThrownBy(() -> new SalaryExpectation(0, Currency.CLP, SalaryBasis.NET))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El monto debe ser mayor que cero");
    }

    @Test
    void rejectsANegativeAmount() {
        assertThatThrownBy(() -> new SalaryExpectation(-1, Currency.CLP, SalaryBasis.NET))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El monto debe ser mayor que cero");
    }

    @Test
    void requiresACurrency() {
        assertThatThrownBy(() -> new SalaryExpectation(2_500_000, null, SalaryBasis.NET))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Indica la moneda");
    }

    @Test
    void requiresToSayIfTheAmountIsGrossOrNet() {
        assertThatThrownBy(() -> new SalaryExpectation(2_500_000, Currency.CLP, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Indica si el monto es bruto o líquido");
    }
}
