
package esprit.canditature.service;

import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.dto.JobResponse;
import esprit.canditature.entity.Candidature;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.CandidatureRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CandidatureService implements ICandidatureServices {

    private final CandidatClient candidatClient;
    private final JobClient jobClient;
    private final CandidatureRepository candidatureRepository;

    // 1. Ajouter une candidature
    @Override
    public CandidatureResponse add(CandidatureRequest request) {

        // Verification des champs obligatoires
        if (request.candidateId() == null
                || request.jobId() == null
                || request.motivation() == null
                || request.motivation().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Les champs obligatoires sont manquants");
        }

        // Regle 5 : Date non future
        LocalDate date = request.applicationDate() != null
                ? request.applicationDate()
                : LocalDate.now();

        if (date.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La date ne peut pas etre dans le futur");
        }

        // Regle 4 : Verification des doublons
        if (candidatureRepository.existsByCandidateIdAndJobId(
                request.candidateId(), request.jobId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Candidature deja existante");
        }

        // Regle 1 : Verifier le candidat avec OpenFeign
        Candidate candidate =
                candidatClient.findById(request.candidateId());

        if (candidate == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Candidat introuvable");
        }

        // Regle 2 : Verifier le job avec OpenFeign
        JobResponse job =
                jobClient.findById(request.jobId());

        if (job == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Job introuvable");
        }

        // Regle 3 : Verifier la disponibilite du job
        if (!Boolean.TRUE.equals(job.available())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Le job n'est pas disponible");
        }

        // Creation de la candidature
        Candidature candidature = new Candidature();

        candidature.setCandidateId(request.candidateId());
        candidature.setJobId(request.jobId());
        candidature.setMotivation(request.motivation());
        candidature.setApplicationDate(date);

        // Enregistrement dans H2
        Candidature saved;

        try {
            saved = candidatureRepository.saveAndFlush(candidature);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Contrainte de donnees non respectee", e);
        }

        // Retourner une candidature enrichie
        return new CandidatureResponse(
                saved.getId(),
                saved.getMotivation(),
                saved.getApplicationDate(),
                candidate,
                job
        );
    }

    // 2. Recuperer les candidatures avec filtres
    @Override
    public List<Candidature> getAll(Long candidateId, Long jobId) {

        if (candidateId != null && jobId != null) {
            return candidatureRepository
                    .findByCandidateIdAndJobId(candidateId, jobId);
        }

        if (candidateId != null) {
            return candidatureRepository
                    .findByCandidateId(candidateId);
        }

        if (jobId != null) {
            return candidatureRepository.findByJobId(jobId);
        }

        return candidatureRepository.findAll();
    }

    // 3. Recuperer une candidature enrichie par ID
    @Override
    public CandidatureResponse getById(Long id) {

        Candidature candidature = findCandidature(id);

        Candidate candidate =
                candidatClient.findById(candidature.getCandidateId());

        JobResponse job =
                jobClient.findById(candidature.getJobId());

        return new CandidatureResponse(
                candidature.getId(),
                candidature.getMotivation(),
                candidature.getApplicationDate(),
                candidate,
                job
        );
    }

    // 4. Modifier une candidature
    @Override
    public Candidature update(Long id, CandidatureRequest request) {

        Candidature candidature = findCandidature(id);

        if (request.motivation() != null) {

            if (request.motivation().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La motivation est obligatoire");
            }

            candidature.setMotivation(request.motivation());
        }

        if (request.applicationDate() != null) {

            if (request.applicationDate().isAfter(LocalDate.now())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La date ne peut pas etre dans le futur");
            }

            candidature.setApplicationDate(
                    request.applicationDate());
        }

        return candidatureRepository.save(candidature);
    }

    // 5. Supprimer une candidature
    @Override
    public void delete(Long id) {

        Candidature candidature = findCandidature(id);

        candidatureRepository.delete(candidature);
    }

    // Methode utilitaire
    private Candidature findCandidature(Long id) {

        return candidatureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable"));
    }
}
