// IAgenceService.java
package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.request.AgenceRequestDTO;
import tn.esprit.autoloc.dto.response.AgenceResponseDTO;

import java.util.List;

public interface IAgenceService {

    AgenceResponseDTO create(AgenceRequestDTO agence);

    AgenceResponseDTO update(Long id, AgenceRequestDTO agence);

    void delete(Long id);

    AgenceResponseDTO findById(Long id);

    List<AgenceResponseDTO> findAll();
}
