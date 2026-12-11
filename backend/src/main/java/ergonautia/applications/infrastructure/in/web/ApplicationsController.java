package ergonautia.applications.infrastructure.in.web;

import ergonautia.applications.application.readmodel.ApplicationDetail;
import ergonautia.applications.application.readmodel.ApplicationSummary;
import ergonautia.applications.application.usecase.CloseApplication;
import ergonautia.applications.application.usecase.GetApplicationDetail;
import ergonautia.applications.application.usecase.ListApplications;
import ergonautia.applications.application.usecase.RegisterSubmission;
import ergonautia.applications.application.usecase.SetSalaryExpectation;
import ergonautia.applications.infrastructure.in.web.api.ApplicationsApi;
import ergonautia.applications.infrastructure.in.web.dto.ClosureRequest;
import ergonautia.applications.infrastructure.in.web.dto.SalaryExpectationRequest;
import ergonautia.applications.infrastructure.in.web.dto.SubmissionRequest;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
    private final GetApplicationDetail getApplicationDetail;
    private final SetSalaryExpectation setSalaryExpectation;
    private final RegisterSubmission registerSubmission;
    private final CloseApplication closeApplication;

    @Override
    @GetMapping
    public List<ApplicationSummary> list() {
        return listApplications.execute();
    }

    @Override
    @GetMapping("/{id}")
    public ApplicationDetail detail(@PathVariable UUID id) {
        return getApplicationDetail.execute(id);
    }

    @PutMapping(path = "/{id}/salary-expectation", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Override
    public ResponseEntity<Void> setSalaryExpectation(@PathVariable UUID id,
            @RequestBody SalaryExpectationRequest request) {
        setSalaryExpectation.execute(id, request.amount(), request.currency(), request.basis());
        return ResponseEntity.noContent().build();
    }

    @PostMapping(path = "/{id}/submission", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Override
    public ResponseEntity<Void> registerSubmission(@PathVariable UUID id, @RequestBody SubmissionRequest request) {
        registerSubmission.execute(id, request.submittedOn(), request.channel());
        return ResponseEntity.noContent().build();
    }

    @PostMapping(path = "/{id}/closure", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Override
    public ResponseEntity<Void> closeApplication(@PathVariable UUID id, @RequestBody ClosureRequest request) {
        closeApplication.execute(id, request.reason());
        return ResponseEntity.noContent().build();
    }
}
