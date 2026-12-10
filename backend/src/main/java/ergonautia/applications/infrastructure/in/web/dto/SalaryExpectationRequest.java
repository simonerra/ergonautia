package ergonautia.applications.infrastructure.in.web.dto;

import ergonautia.applications.domain.salary.Currency;
import ergonautia.applications.domain.salary.SalaryBasis;

/** Body of PUT /api/applications/{id}/salary-expectation: what the form sends. */
public record SalaryExpectationRequest(long amount, Currency currency, SalaryBasis basis) {
}
