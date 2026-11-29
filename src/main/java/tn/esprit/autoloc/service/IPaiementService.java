// IPaiementService.java
package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.request.PaiementRequestDTO;
import tn.esprit.autoloc.dto.response.PaiementResponseDTO;

import java.util.List;

public interface IPaiementService {

    PaiementResponseDTO create(PaiementRequestDTO paiement);

    PaiementResponseDTO update(Long id, PaiementRequestDTO paiement);

    void delete(Long id);

    PaiementResponseDTO findById(Long id);

    List<PaiementResponseDTO> findAll();
}
