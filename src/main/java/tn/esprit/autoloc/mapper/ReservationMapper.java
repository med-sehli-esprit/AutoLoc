package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.request.ReservationRequestDTO;
import tn.esprit.autoloc.dto.response.ReservationResponseDTO;

import java.math.BigDecimal;

@Component
public class ReservationMapper {
    public Reservation toEntity(ReservationRequestDTO request) {
        Reservation reservation = new Reservation();
        reservation.setDateDebut(request.dateDebut());
        reservation.setDateFin(request.dateFin());
        reservation.setStatut(request.statut());
        return reservation;
    }

    public ReservationResponseDTO toResponse(Reservation reservation) {
        Long clientId = reservation.getClient() == null ? null : reservation.getClient().getIdClient();
        Long vehiculeId = reservation.getVehicule() == null ? null : reservation.getVehicule().getIdVehicule();
        Contrat contrat = reservation.getContrat();
        Long contratId = contrat == null ? null : contrat.getIdContrat();
        BigDecimal montantTotal = contrat == null ? null : contrat.getMontantTotal();
        return new ReservationResponseDTO(reservation.getIdReservation(), reservation.getDateDebut(),
                reservation.getDateFin(), reservation.getStatut(), clientId, vehiculeId,
                contratId, montantTotal);
    }
}
