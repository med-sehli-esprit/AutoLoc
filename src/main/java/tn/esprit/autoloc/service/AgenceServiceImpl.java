package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.dto.request.AgenceRequestDTO;
import tn.esprit.autoloc.dto.response.AgenceResponseDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.AgenceMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final AgenceMapper agenceMapper;

    @Override
    @Transactional
    public AgenceResponseDTO create(AgenceRequestDTO request) {
        return agenceMapper.toResponse(agenceRepository.save(agenceMapper.toEntity(request)));
    }

    @Override
    @Transactional
    public AgenceResponseDTO update(Long id, AgenceRequestDTO request) {
        Agence agence = findEntityById(id);
        agence.setNom(request.nom());
        agence.setVille(request.ville());
        agence.setAdresse(request.adresse());
        agence.setTelephone(request.telephone());
        return agenceMapper.toResponse(agenceRepository.save(agence));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        agenceRepository.delete(findEntityById(id));
    }

    @Override
    public AgenceResponseDTO findById(Long id) {
        return agenceMapper.toResponse(findEntityById(id));
    }

    @Override
    public List<AgenceResponseDTO> findAll() {
        return agenceRepository.findAll().stream().map(agenceMapper::toResponse).toList();
    }

    private Agence findEntityById(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable : id=" + id));
    }
}
