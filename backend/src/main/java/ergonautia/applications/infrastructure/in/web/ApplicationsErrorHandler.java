package ergonautia.applications.infrastructure.in.web;

import ergonautia.applications.application.exception.ApplicationNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates the rules the domain enforces into HTTP, as a ProblemDetail (RFC
 * 9457) whose detail is the message
 * in Spanish: invalid data is a 400, a rule that forbids the action in the
 * current state is a 409, and an
 * unknown application is a 404. Only applies to this module's controller.
 */
@RestControllerAdvice(assignableTypes = ApplicationsController.class)
class ApplicationsErrorHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail invalidData(IllegalArgumentException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        problem.setTitle("Datos inválidos");
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail unreadableBody() {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es válido");
        problem.setTitle("Datos inválidos");
        return problem;
    }

    @ExceptionHandler(IllegalStateException.class)
    ProblemDetail notAllowedInThisState(IllegalStateException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        problem.setTitle("Acción no permitida");
        return problem;
    }

    @ExceptionHandler(ApplicationNotFoundException.class)
    ProblemDetail notFound(ApplicationNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        problem.setTitle("Postulación no encontrada");
        return problem;
    }
}
