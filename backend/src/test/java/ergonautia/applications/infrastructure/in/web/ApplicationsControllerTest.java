package ergonautia.applications.infrastructure.in.web;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ergonautia.applications.application.exception.ApplicationNotFoundException;
import ergonautia.applications.application.usecase.CloseApplication;
import ergonautia.applications.application.readmodel.ApplicationDetail;
import ergonautia.applications.application.readmodel.ApplicationSummary;
import ergonautia.applications.application.readmodel.ApplicationSummary.SalaryExpectationSummary;
import ergonautia.applications.application.usecase.GetApplicationDetail;
import ergonautia.applications.application.usecase.ListApplications;
import ergonautia.applications.application.usecase.RegisterSubmission;
import ergonautia.applications.application.usecase.SetSalaryExpectation;
import ergonautia.applications.domain.closing.ClosingReason;
import ergonautia.applications.domain.salary.Currency;
import ergonautia.applications.domain.salary.SalaryBasis;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** The web adapter alone: it translates HTTP into a call to the use case. No Docker, no database. */
@WebMvcTest(ApplicationsController.class)
class ApplicationsControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ListApplications listApplications;

    @MockitoBean
    GetApplicationDetail getApplicationDetail;

    @MockitoBean
    SetSalaryExpectation setSalaryExpectation;

    @MockitoBean
    RegisterSubmission registerSubmission;

    @MockitoBean
    CloseApplication closeApplication;

    @Test
    void listRespondsOkWithTheSubmissionOfEachApplication() throws Exception {
        when(listApplications.execute()).thenReturn(List.of(
                new ApplicationSummary(UUID.randomUUID().toString(), "Acme", "Backend Developer", "SUBMITTED", null,
                        new ApplicationDetail.SubmissionSummary(LocalDate.of(2026, 12, 7), "LinkedIn")),
                new ApplicationSummary(UUID.randomUUID().toString(), "Initech", "QA", "INTERESTED", null, null)));

        mvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].submission.submittedOn").value("2026-12-07"))
                .andExpect(jsonPath("$[0].submission.channel").value("LinkedIn"))
                .andExpect(jsonPath("$[1].submission").doesNotExist());
    }

    @Test
    void getDetailRespondsOkWithTheDetailOfTheApplication() throws Exception {
        UUID id = UUID.randomUUID();
        when(getApplicationDetail.execute(id)).thenReturn(new ApplicationDetail(id.toString(), "Acme",
                "Backend Developer", "SUBMITTED", new SalaryExpectationSummary(2_500_000L, "CLP", "NET"),
                new ApplicationDetail.SubmissionSummary(LocalDate.of(2026, 12, 9), "LinkedIn"), null));

        mvc.perform(get("/api/applications/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.company").value("Acme"))
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.submission.submittedOn").value("2026-12-09"))
                .andExpect(jsonPath("$.submission.channel").value("LinkedIn"))
                .andExpect(jsonPath("$.salaryExpectation.amount").value(2500000))
                .andExpect(jsonPath("$.closingReason").doesNotExist());
    }

    @Test
    void getDetailOfAnUnknownApplicationIsNotFoundWithAProblemDetailInSpanish() throws Exception {
        UUID id = UUID.randomUUID();
        when(getApplicationDetail.execute(id)).thenThrow(new ApplicationNotFoundException(id));

        mvc.perform(get("/api/applications/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Postulación no encontrada"))
                .andExpect(jsonPath("$.detail").value("No existe la postulación " + id));
    }

    @Test
    void putSalaryExpectationCallsTheUseCaseAndRespondsNoContent() throws Exception {
        UUID id = UUID.randomUUID();

        mvc.perform(put("/api/applications/{id}/salary-expectation", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "amount": 2500000, "currency": "CLP", "basis": "NET" }
                                """))
                .andExpect(status().isNoContent());

        verify(setSalaryExpectation).execute(id, 2_500_000L, Currency.CLP, SalaryBasis.NET);
    }

    @Test
    void anInvalidSalaryExpectationIsABadRequestWithTheDomainMessage() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new IllegalArgumentException("El monto debe ser mayor que cero"))
                .when(setSalaryExpectation).execute(id, 0L, Currency.CLP, SalaryBasis.NET);

        putSalaryExpectation(id, """
                { "amount": 0, "currency": "CLP", "basis": "NET" }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El monto debe ser mayor que cero"));
    }

    @Test
    void aBodyThatCannotBeReadIsABadRequestInSpanish() throws Exception {
        putSalaryExpectation(UUID.randomUUID(), """
                { "amount": 2500000, "currency": "EUR", "basis": "NET" }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El cuerpo de la petición no es válido"));
    }

    @Test
    void aFinishedApplicationIsAConflictWithTheDomainMessage() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new IllegalStateException("La postulación está terminada"))
                .when(setSalaryExpectation).execute(id, 2_500_000L, Currency.CLP, SalaryBasis.NET);

        putSalaryExpectation(id, """
                { "amount": 2500000, "currency": "CLP", "basis": "NET" }
                """)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("La postulación está terminada"));
    }

    @Test
    void anUnknownApplicationIsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ApplicationNotFoundException(id))
                .when(setSalaryExpectation).execute(id, 2_500_000L, Currency.CLP, SalaryBasis.NET);

        putSalaryExpectation(id, """
                { "amount": 2500000, "currency": "CLP", "basis": "NET" }
                """)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe la postulación " + id));
    }

    @Test
    void postSubmissionCallsTheUseCaseAndRespondsNoContent() throws Exception {
        UUID id = UUID.randomUUID();

        postSubmission(id, """
                { "submittedOn": "2026-12-09", "channel": "LinkedIn" }
                """)
                .andExpect(status().isNoContent());

        verify(registerSubmission).execute(id, LocalDate.of(2026, 12, 9), "LinkedIn");
    }

    @Test
    void anInvalidSubmissionIsABadRequestWithTheDomainMessage() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new IllegalArgumentException("El canal es obligatorio"))
                .when(registerSubmission).execute(id, LocalDate.of(2026, 12, 9), " ");

        postSubmission(id, """
                { "submittedOn": "2026-12-09", "channel": " " }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El canal es obligatorio"));
    }

    @Test
    void aSubmissionBodyThatCannotBeReadIsABadRequestInSpanish() throws Exception {
        postSubmission(UUID.randomUUID(), """
                { "submittedOn": "ayer", "channel": "LinkedIn" }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El cuerpo de la petición no es válido"));
    }

    @Test
    void anAlreadySubmittedApplicationIsAConflictWithTheDomainMessage() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new IllegalStateException("La postulación ya fue enviada"))
                .when(registerSubmission).execute(id, LocalDate.of(2026, 12, 9), "LinkedIn");

        postSubmission(id, """
                { "submittedOn": "2026-12-09", "channel": "LinkedIn" }
                """)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("La postulación ya fue enviada"));
    }

    @Test
    void submittingAnUnknownApplicationIsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ApplicationNotFoundException(id))
                .when(registerSubmission).execute(id, LocalDate.of(2026, 12, 9), "LinkedIn");

        postSubmission(id, """
                { "submittedOn": "2026-12-09", "channel": "LinkedIn" }
                """)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe la postulación " + id));
    }

    @Test
    void postClosureCallsTheUseCaseAndRespondsNoContent() throws Exception {
        UUID id = UUID.randomUUID();

        postClosure(id, """
                { "reason": "NOT_INTERESTED" }
                """)
                .andExpect(status().isNoContent());

        verify(closeApplication).execute(id, ClosingReason.NOT_INTERESTED);
    }

    @Test
    void aClosureWithAnUnknownReasonIsABadRequestInSpanish() throws Exception {
        postClosure(UUID.randomUUID(), """
                { "reason": "BORED" }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El cuerpo de la petición no es válido"));
    }

    @Test
    void aClosureWithoutReasonIsABadRequestWithTheDomainMessage() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new IllegalArgumentException("Indica el motivo de cierre"))
                .when(closeApplication).execute(id, null);

        postClosure(id, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Indica el motivo de cierre"));
    }

    @Test
    void closingAFinishedApplicationIsAConflictWithTheDomainMessage() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new IllegalStateException("La postulación está terminada"))
                .when(closeApplication).execute(id, ClosingReason.NO_RESPONSE);

        postClosure(id, """
                { "reason": "NO_RESPONSE" }
                """)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("La postulación está terminada"));
    }

    @Test
    void closingAnUnknownApplicationIsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ApplicationNotFoundException(id))
                .when(closeApplication).execute(id, ClosingReason.NO_RESPONSE);

        postClosure(id, """
                { "reason": "NO_RESPONSE" }
                """)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe la postulación " + id));
    }

    private ResultActions postClosure(UUID id, String body) throws Exception {
        return mvc.perform(post("/api/applications/{id}/closure", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions postSubmission(UUID id, String body) throws Exception {
        return mvc.perform(post("/api/applications/{id}/submission", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions putSalaryExpectation(UUID id, String body) throws Exception {
        return mvc.perform(put("/api/applications/{id}/salary-expectation", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
