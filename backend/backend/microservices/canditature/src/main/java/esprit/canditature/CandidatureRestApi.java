
package esprit.canditature;

import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.JobResponse;
import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.entity.Candidature;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.service.ICandidatureServices;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mic3/candidature")
@RequiredArgsConstructor
public class CandidatureRestApi {

    private final ICandidatureServices candidatureService;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    @Value("${server.port}")
    private String port;

    // Test du microservice
    @GetMapping("/hello")
    public String sayHello() {
        return "Hello Im microservice 3! Instance : " + port;
    }

    // Recuperer un candidat avec Feign
    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable("id") Long id) {
        return candidatClient.findById(id);
    }

    // Recuperer un job avec Feign
    @GetMapping("/job/{id}")
    public JobResponse getJob(@PathVariable("id") Long id) {
        return jobClient.findById(id);
    }

    // Ajouter une candidature
    @PostMapping("/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public CandidatureResponse add(
            @RequestBody CandidatureRequest request) {

        return candidatureService.add(request);
    }

    // Recuperer toutes les candidatures avec filtres
    @GetMapping("/applications")
    public List<Candidature> getAll(
            @RequestParam(value = "candidateId", required = false)
            Long candidateId,
            @RequestParam(value = "jobId", required = false)
            Long jobId) {

        return candidatureService.getAll(candidateId, jobId);
    }

    // Recuperer une candidature enrichie par ID
    @GetMapping("/applications/{id}")
    public CandidatureResponse getById(
            @PathVariable("id") Long id) {

        return candidatureService.getById(id);
    }

    // Modifier une candidature
    @PutMapping("/applications/{id}")
    public Candidature update(
            @PathVariable("id") Long id,
            @RequestBody CandidatureRequest request) {

        return candidatureService.update(id, request);
    }

    // Supprimer une candidature
    @DeleteMapping("/applications/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {

        candidatureService.delete(id);
    }
}
