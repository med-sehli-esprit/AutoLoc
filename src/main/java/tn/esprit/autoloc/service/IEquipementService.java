// IEquipementService.java
package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.request.EquipementRequestDTO;
import tn.esprit.autoloc.dto.response.EquipementResponseDTO;

import java.util.List;

public interface IEquipementService {

    EquipementResponseDTO create(EquipementRequestDTO equipement);

    EquipementResponseDTO update(Long id, EquipementRequestDTO equipement);

    void delete(Long id);

    EquipementResponseDTO findById(Long id);

    List<EquipementResponseDTO> findAll();
}
