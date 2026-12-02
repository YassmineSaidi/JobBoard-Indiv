
package esprit.canditature.service;

import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.entity.Candidature;

import java.util.List;

public interface ICandidatureServices {

    CandidatureResponse add(CandidatureRequest request);

    List<Candidature> getAll(Long candidateId, Long jobId);

    CandidatureResponse getById(Long id);

    Candidature update(Long id, CandidatureRequest request);

    void delete(Long id);
}
