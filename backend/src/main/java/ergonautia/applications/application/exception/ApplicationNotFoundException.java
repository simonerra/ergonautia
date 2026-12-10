package ergonautia.applications.application.exception;

import java.util.UUID;

/** There is no application with that id. */
public class ApplicationNotFoundException extends RuntimeException {

    public ApplicationNotFoundException(UUID id) {
        super("No existe la postulación " + id);
    }
}
