// IContratService.java
package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.request.ContratRequestDTO;
import tn.esprit.autoloc.dto.response.ContratResponseDTO;

import java.util.List;

public interface IContratService {

    ContratResponseDTO create(ContratRequestDTO contrat);

    ContratResponseDTO update(Long id, ContratRequestDTO contrat);

    void delete(Long id);

    ContratResponseDTO findById(Long id);

    List<ContratResponseDTO> findAll();
}
