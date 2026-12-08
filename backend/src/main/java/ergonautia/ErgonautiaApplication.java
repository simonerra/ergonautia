package ergonautia;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(
        title = "Ergonautia API",
        version = "0.1.0",
        description = "API local de Ergonautia para gestionar la búsqueda de empleo y las postulaciones."))
public class ErgonautiaApplication {

    public static void main(String[] args) {
        SpringApplication.run(ErgonautiaApplication.class, args);
    }
}
