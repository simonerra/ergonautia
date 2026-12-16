package ergonautia.applications.infrastructure.in.web.api;

import ergonautia.applications.application.readmodel.ApplicationDetail;
import ergonautia.applications.application.readmodel.ApplicationSummary;
import ergonautia.applications.infrastructure.in.web.dto.ClosureRequest;
import ergonautia.applications.infrastructure.in.web.dto.SalaryExpectationRequest;
import ergonautia.applications.infrastructure.in.web.dto.SubmissionRequest;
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

    @Operation(summary = "Listar postulaciones",
            description = "Devuelve todas las postulaciones, de la más reciente a la más antigua, con empresa, puesto, "
                    + "estado, expectativa de sueldo y envío (fecha y canal). Lo que la postulación no tiene viene "
                    + "como null.")
    @ApiResponse(responseCode = "200", description = "Lista de postulaciones; vacía si no hay ninguna.")
    List<ApplicationSummary> list();

    @Operation(summary = "Ver el detalle de una postulación",
            description = "Devuelve los datos actuales de la postulación: empresa, puesto, estado, envío, "
                    + "expectativa de sueldo y motivo de cierre. Lo que la postulación no tiene viene como null.")
    @ApiResponse(responseCode = "200", description = "Detalle de la postulación.")
    @ApiResponse(responseCode = "404", description = "No existe la postulación.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    ApplicationDetail detail(UUID id);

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

    @Operation(summary = "Registrar el envío",
            description = "Registra que la persona envió la postulación, con la fecha y el canal. "
                    + "La postulación pasa de Interesado a Enviada. Solo se puede registrar una vez.")
    @ApiResponse(responseCode = "204", description = "Envío registrado.")
    @ApiResponse(responseCode = "400", description = "Datos inválidos: canal vacío o fecha futura. El detalle lo dice, en español.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "No existe la postulación.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "La postulación ya fue enviada.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<Void> registerSubmission(UUID id, SubmissionRequest request);

    @Operation(summary = "Cerrar la postulación",
            description = "Cierra una postulación interesada o enviada con su motivo: NO_RESPONSE (sin respuesta) "
                    + "o NOT_INTERESTED (ya no me interesa). La postulación pasa a Cerrada, un estado final.")
    @ApiResponse(responseCode = "204", description = "Postulación cerrada.")
    @ApiResponse(responseCode = "400", description = "Falta el motivo o no es uno de los válidos. El detalle lo dice, en español.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "No existe la postulación.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "La postulación está terminada o ya está en proceso (en ese caso se retira, no se cierra).",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<Void> closeApplication(UUID id, ClosureRequest request);
}
