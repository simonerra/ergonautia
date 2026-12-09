package ergonautia.jobpostings.infrastructure.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates the rules the domain enforces into HTTP: an invalid job posting is a 400 with a ProblemDetail
 * (RFC 9457) whose detail is the domain's message, in Spanish. Only applies to this module's controller.
 */
@RestControllerAdvice(assignableTypes = JobPostingsController.class)
class JobPostingsErrorHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail invalidJobPosting(IllegalArgumentException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        problem.setTitle("Aviso inválido");
        return problem;
    }
}
