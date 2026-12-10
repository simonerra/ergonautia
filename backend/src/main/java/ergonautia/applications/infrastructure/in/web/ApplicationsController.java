package ergonautia.applications.infrastructure.in.web;

import ergonautia.applications.application.readmodel.ApplicationSummary;
import ergonautia.applications.application.usecase.ListApplications;
import ergonautia.applications.application.usecase.SetSalaryExpectation;
import ergonautia.applications.infrastructure.in.web.api.ApplicationsApi;
import ergonautia.applications.infrastructure.in.web.dto.SalaryExpectationRequest;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Inbound adapter: HTTP. */
@RestController
@RequestMapping(path = "/api/applications", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
class ApplicationsController implements ApplicationsApi {

    private final ListApplications listApplications;
    private final SetSalaryExpectation setSalaryExpectation;

    @Override
    @GetMapping
    public List<ApplicationSummary> list() {
        return listApplications.execute();
    }

    @PutMapping(path = "/{id}/salary-expectation", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Override
    public ResponseEntity<Void> setSalaryExpectation(@PathVariable UUID id,
            @RequestBody SalaryExpectationRequest request) {
        setSalaryExpectation.execute(id, request.amount(), request.currency(), request.basis());
        return ResponseEntity.noContent().build();
    }
}
