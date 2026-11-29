// IMaintenanceService.java
package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.request.MaintenanceRequestDTO;
import tn.esprit.autoloc.dto.response.MaintenanceResponseDTO;

import java.util.List;

public interface IMaintenanceService {

    MaintenanceResponseDTO create(MaintenanceRequestDTO maintenance);

    MaintenanceResponseDTO update(Long id, MaintenanceRequestDTO maintenance);

    void delete(Long id);

    MaintenanceResponseDTO findById(Long id);

    List<MaintenanceResponseDTO> findAll();
}
