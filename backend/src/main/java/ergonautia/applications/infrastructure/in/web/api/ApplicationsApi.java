package ergonautia.applications.infrastructure.in.web.api;

import ergonautia.applications.application.readmodel.ApplicationSummary;
import ergonautia.applications.infrastructure.in.web.dto.SalaryExpectationRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

/** The contract of the Applications API for OpenAPI. The controller implements it and adds the HTTP mapping. */
public interface ApplicationsApi {

    List<ApplicationSummary> list();

    @Operation(summary = "Definir la expectativa de sueldo",
            description = "Define el sueldo mensual que la persona pide en la postulación. "
                    + "Una nueva expectativa reemplaza a la anterior.")
    @ApiResponse(responseCode = "204", description = "Expectativa definida.")
    @ApiResponse(responseCode = "400", description = "Datos inválidos: el detalle dice qué falta, en español.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "No existe la postulación.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "La postulación está terminada y no acepta más cambios.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<Void> setSalaryExpectation(UUID id, SalaryExpectationRequest request);
}
