// MaintenanceServiceImpl.java
package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.request.MaintenanceRequestDTO;
import tn.esprit.autoloc.dto.response.MaintenanceResponseDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.MaintenanceMapper;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final IMaintenanceRepository maintenanceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final MaintenanceMapper maintenanceMapper;

    @Override
    @Transactional
    public MaintenanceResponseDTO create(MaintenanceRequestDTO request) {
        Maintenance maintenance = maintenanceMapper.toEntity(request);
        maintenance.setVehicule(findVehicule(request.vehiculeId()));
        return maintenanceMapper.toResponse(maintenanceRepository.save(maintenance));
    }

    @Override
    @Transactional
    public MaintenanceResponseDTO update(Long id, MaintenanceRequestDTO request) {
        Maintenance maintenance = findEntityById(id);
        maintenance.setDateDebut(request.dateDebut());
        maintenance.setDateFin(request.dateFin());
        maintenance.setDescription(request.description());
        maintenance.setVehicule(findVehicule(request.vehiculeId()));
        return maintenanceMapper.toResponse(maintenanceRepository.save(maintenance));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        maintenanceRepository.delete(findEntityById(id));
    }

    @Override
    public MaintenanceResponseDTO findById(Long id) {
        return maintenanceMapper.toResponse(findEntityById(id));
    }

    @Override
    public List<MaintenanceResponseDTO> findAll() {
        return maintenanceRepository.findAll().stream().map(maintenanceMapper::toResponse).toList();
    }

    private Maintenance findEntityById(Long id) {
        return maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance introuvable : id=" + id));
    }

    private Vehicule findVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable : id=" + id));
    }
}
