package tn.esprit.autoloc.dto.response;

import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;

public record ReservationResponseDTO(Long idReservation, LocalDate dateDebut, LocalDate dateFin,
                                    StatutReservation statut, Long clientId, Long vehiculeId) {
}
