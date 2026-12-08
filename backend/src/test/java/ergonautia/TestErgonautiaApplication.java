package ergonautia;

import java.util.stream.Stream;
import org.springframework.boot.SpringApplication;

/**
 * Runs the app against a throwaway database: `./mvnw spring-boot:test-run`. Used by the e2e tests.
 * Docker Compose stays off, so the person's real database is never started or touched.
 */
public class TestErgonautiaApplication {

    public static void main(String[] args) {
        String[] withoutCompose = Stream.concat(Stream.of("--spring.docker.compose.enabled=false"), Stream.of(args))
                .toArray(String[]::new);
        SpringApplication.from(ErgonautiaApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(withoutCompose);
    }
}
