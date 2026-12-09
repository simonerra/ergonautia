package ergonautia.jobpostings.infrastructure.in.web;

import ergonautia.jobpostings.application.usecase.MarkJobPostingOfInterest;
import java.net.URI;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Inbound adapter: HTTP. */
@RestController
@RequestMapping(path = "/api/job-postings", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
class JobPostingsController {

    private final MarkJobPostingOfInterest markJobPostingOfInterest;

    /** One transaction: the job posting and its application (created by a listener) are saved together, or neither. */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    ResponseEntity<CreatedJobPosting> markOfInterest(@RequestBody JobPostingRequest request) {
        UUID id = markJobPostingOfInterest.execute(request.company(), request.role(), request.url(),
                request.description());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).body(new CreatedJobPosting(id.toString()));
    }

    /** Body of the request: what the form sends. */
    record JobPostingRequest(String company, String role, String url, String description) {
    }

    /** Body of the response: the id of the new job posting. */
    record CreatedJobPosting(String id) {
    }
}
