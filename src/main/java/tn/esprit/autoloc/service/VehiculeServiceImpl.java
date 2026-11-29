package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.request.MaintenanceRequestDTO;
import tn.esprit.autoloc.dto.request.VehiculeRequestDTO;
import tn.esprit.autoloc.dto.response.VehiculeDTO;
import tn.esprit.autoloc.exception.DuplicateResourceException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.MaintenanceMapper;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final VehiculeMapper vehiculeMapper;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final MaintenanceMapper maintenanceMapper;

    @Override
    @Transactional
    public VehiculeDTO create(VehiculeRequestDTO request) {
        if (vehiculeRepository.existsByImmatriculation(request.immatriculation())) {
            throw new DuplicateResourceException(
                    "Immatriculation déjà utilisée : " + request.immatriculation());
        }
        Vehicule vehicule = vehiculeMapper.toEntity(request);
        vehicule.setAgence(findAgence(request.agenceId()));
        if (vehicule.getStatut() == null) {
            vehicule.setStatut(StatutVehicule.DISPONIBLE);
        }
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeDTO update(Long id, VehiculeRequestDTO request) {
        Vehicule existing = findEntityById(id);
        boolean immatriculationChangee =
                !existing.getImmatriculation().equals(request.immatriculation());
        if (immatriculationChangee
                && vehiculeRepository.existsByImmatriculation(request.immatriculation())) {
            throw new DuplicateResourceException(
                    "Immatriculation déjà utilisée : " + request.immatriculation());
        }
        existing.setImmatriculation(request.immatriculation());
        existing.setMarque(request.marque());
        existing.setModele(request.modele());
        existing.setCategorie(request.categorie());
        existing.setTarifJournalier(request.tarifJournalier());
        existing.setStatut(request.statut());
        existing.setAgence(findAgence(request.agenceId()));
        return vehiculeMapper.toResponse(vehiculeRepository.save(existing));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        vehiculeRepository.delete(findEntityById(id));
    }

    @Override
    public VehiculeDTO findById(Long id) {
        return vehiculeMapper.toResponse(findEntityById(id));
    }

    @Override
    public List<VehiculeDTO> findAll() {
        return vehiculeRepository.findAll().stream().map(vehiculeMapper::toResponse).toList();
    }

    @Override
    public List<VehiculeDTO> findByStatut(StatutVehicule statut) {
        return vehiculeRepository.findByStatut(statut).stream().map(vehiculeMapper::toResponse).toList();
    }

    @Override
    public List<VehiculeDTO> findByAgence(Long idAgence) {
        return vehiculeRepository.findByAgence_IdAgence(idAgence).stream().map(vehiculeMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = findEntityById(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Équipement introuvable : id=" + idEquipement));
        boolean nouvelEquipement = vehicule.getEquipements().add(equipement);
        if (!equipement.getVehicules().contains(vehicule)) {
            equipement.getVehicules().add(vehicule);
        }
        if (nouvelEquipement) {
            vehiculeRepository.save(vehicule);
        }
        return vehiculeMapper.toResponse(vehicule);
    }

    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Véhicule introuvable : immatriculation=" + immatriculation));
        Maintenance maintenance = maintenanceMapper.toEntity(new MaintenanceRequestDTO(
                LocalDate.now(), null, description, vehicule.getIdVehicule()));
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);
        return vehiculeMapper.toResponse(vehicule);
    }

    private Vehicule findEntityById(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable : id=" + id));
    }

    private Agence findAgence(Long agenceId) {
        return agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable : id=" + agenceId));
    }
}
