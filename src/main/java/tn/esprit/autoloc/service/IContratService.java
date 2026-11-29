// IContratService.java
package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.request.ContratRequestDTO;
import tn.esprit.autoloc.dto.response.ContratDTO;

import java.time.LocalDate;
import java.util.List;

public interface IContratService {

    ContratDTO create(ContratRequestDTO contrat);

    ContratDTO update(Long id, ContratRequestDTO contrat);

    void delete(Long id);

    ContratDTO findById(Long id);

    List<ContratDTO> findAll();

    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);
}
