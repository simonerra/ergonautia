package ergonautia.applications.infrastructure.in.web;

import ergonautia.applications.application.usecase.ApplicationSummary;
import ergonautia.applications.application.usecase.ListApplications;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Inbound adapter: HTTP. */
@RestController
@RequestMapping(path = "/api/applications", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
class ApplicationsController {

    private final ListApplications listApplications;

    @GetMapping
    List<ApplicationSummary> list() {
        return listApplications.execute();
    }
}
