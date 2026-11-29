// EquipementServiceImpl.java
package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.request.EquipementRequestDTO;
import tn.esprit.autoloc.dto.response.EquipementResponseDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.EquipementMapper;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EquipementServiceImpl implements IEquipementService {

    private final IEquipementRepository equipementRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final EquipementMapper equipementMapper;

    @Override
    @Transactional
    public EquipementResponseDTO create(EquipementRequestDTO request) {
        Equipement equipement = equipementMapper.toEntity(request);
        equipement.setVehicules(resolveVehicules(request));
        return equipementMapper.toResponse(equipementRepository.save(equipement));
    }

    @Override
    @Transactional
    public EquipementResponseDTO update(Long id, EquipementRequestDTO request) {
        Equipement equipement = findEntityById(id);
        equipement.setLibelle(request.libelle());
        equipement.setVehicules(resolveVehicules(request));
        return equipementMapper.toResponse(equipementRepository.save(equipement));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        equipementRepository.delete(findEntityById(id));
    }

    @Override
    public EquipementResponseDTO findById(Long id) {
        return equipementMapper.toResponse(findEntityById(id));
    }

    @Override
    public List<EquipementResponseDTO> findAll() {
        return equipementRepository.findAll().stream().map(equipementMapper::toResponse).toList();
    }

    private Equipement findEntityById(Long id) {
        return equipementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement introuvable : id=" + id));
    }

    private java.util.Set<Vehicule> resolveVehicules(EquipementRequestDTO request) {
        List<Vehicule> vehicules = vehiculeRepository.findAllById(request.vehiculeIds());
        if (vehicules.size() != request.vehiculeIds().size()) {
            throw new ResourceNotFoundException("Un ou plusieurs véhicules sont introuvables");
        }
        return new java.util.HashSet<>(vehicules);
    }
}
