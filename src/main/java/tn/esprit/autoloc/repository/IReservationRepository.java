// IReservationRepository.java
package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

    @Query("""
            select r from Reservation r
            join fetch r.vehicule
            where r.statut = :statutConfirmee
              and (r.dateFin < :aujourdhui
                   or (r.dateDebut <= :aujourdhui and r.dateFin >= :aujourdhui))
            """)
    List<Reservation> findConfirmedExpiredOrOngoingWithVehicle(
            @Param("statutConfirmee") StatutReservation statutConfirmee,
            @Param("aujourdhui") LocalDate aujourdhui);
}
