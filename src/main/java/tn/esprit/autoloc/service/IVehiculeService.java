package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.dto.request.VehiculeRequestDTO;
import tn.esprit.autoloc.dto.response.VehiculeDTO;

import java.util.List;

public interface IVehiculeService {

    VehiculeDTO create(VehiculeRequestDTO vehicule);

    VehiculeDTO update(Long id, VehiculeRequestDTO vehicule);

    void delete(Long id);

    VehiculeDTO findById(Long id);

    List<VehiculeDTO> findAll();

    List<VehiculeDTO> findByStatut(StatutVehicule statut);

    List<VehiculeDTO> findByAgence(Long idAgence);

    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);

    VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);
}
