package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.dto.request.VehiculeRequestDTO;
import tn.esprit.autoloc.dto.response.VehiculeResponseDTO;

import java.util.List;

public interface IVehiculeService {

    VehiculeResponseDTO create(VehiculeRequestDTO vehicule);

    VehiculeResponseDTO update(Long id, VehiculeRequestDTO vehicule);

    void delete(Long id);

    VehiculeResponseDTO findById(Long id);

    List<VehiculeResponseDTO> findAll();

    List<VehiculeResponseDTO> findByStatut(StatutVehicule statut);

    List<VehiculeResponseDTO> findByAgence(Long idAgence);
}
