// IReservationService.java
package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.request.ReservationRequestDTO;
import tn.esprit.autoloc.dto.response.ReservationResponseDTO;

import java.util.List;

public interface IReservationService {

    ReservationResponseDTO create(ReservationRequestDTO reservation);

    ReservationResponseDTO update(Long id, ReservationRequestDTO reservation);

    void delete(Long id);

    ReservationResponseDTO findById(Long id);

    List<ReservationResponseDTO> findAll();
}
