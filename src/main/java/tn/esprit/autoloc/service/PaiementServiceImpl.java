// PaiementServiceImpl.java
package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.dto.request.PaiementRequestDTO;
import tn.esprit.autoloc.dto.response.PaiementResponseDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.PaiementMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IPaiementRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaiementServiceImpl implements IPaiementService {

    private final IPaiementRepository paiementRepository;
    private final IContratRepository contratRepository;
    private final PaiementMapper paiementMapper;

    @Override
    @Transactional
    public PaiementResponseDTO create(PaiementRequestDTO request) {
        Paiement paiement = paiementMapper.toEntity(request);
        paiement.setContrat(findContrat(request.contratId()));
        return paiementMapper.toResponse(paiementRepository.save(paiement));
    }

    @Override
    @Transactional
    public PaiementResponseDTO update(Long id, PaiementRequestDTO request) {
        Paiement paiement = findEntityById(id);
        paiement.setMontant(request.montant());
        paiement.setDatePaiement(request.datePaiement());
        paiement.setModePaiement(request.modePaiement());
        paiement.setContrat(findContrat(request.contratId()));
        return paiementMapper.toResponse(paiementRepository.save(paiement));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        paiementRepository.delete(findEntityById(id));
    }

    @Override
    public PaiementResponseDTO findById(Long id) {
        return paiementMapper.toResponse(findEntityById(id));
    }

    @Override
    public List<PaiementResponseDTO> findAll() {
        return paiementRepository.findAll().stream().map(paiementMapper::toResponse).toList();
    }

    private Paiement findEntityById(Long id) {
        return paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement introuvable : id=" + id));
    }

    private Contrat findContrat(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat introuvable : id=" + id));
    }
}
