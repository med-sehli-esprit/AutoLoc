package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private static final ZoneId ZONE_TUNIS = ZoneId.of("Africa/Tunis");

    private final IReservationRepository reservationRepository;

    @Scheduled(cron = "0 0 1 * * *", zone = "Africa/Tunis")
    @Transactional
    public void terminerLocationsEchuesChaqueJour() {
        terminerLocationsEchues(LocalDate.now(ZONE_TUNIS));
    }

    @Transactional
    public void terminerLocationsEchues(LocalDate aujourdhui) {
        List<Reservation> reservations = reservationRepository.findConfirmedExpiredOrOngoingWithVehicle(
                StatutReservation.CONFIRMEE, aujourdhui);

        Set<Long> vehiculesAvecReservationEnCours = new HashSet<>();
        for (Reservation reservation : reservations) {
            if (estEnCours(reservation, aujourdhui)) {
                vehiculesAvecReservationEnCours.add(reservation.getVehicule().getIdVehicule());
            }
        }

        int reservationsTerminees = 0;
        int vehiculesRendusDisponibles = 0;
        for (Reservation reservation : reservations) {
            if (!estEchue(reservation, aujourdhui)) {
                continue;
            }

            reservation.setStatut(StatutReservation.TERMINEE);
            reservationsTerminees++;

            Vehicule vehicule = reservation.getVehicule();
            if (vehicule.getStatut() != StatutVehicule.MAINTENANCE
                    && !vehiculesAvecReservationEnCours.contains(vehicule.getIdVehicule())
                    && vehicule.getStatut() != StatutVehicule.DISPONIBLE) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                vehiculesRendusDisponibles++;
            }
        }

        log.info("Locations terminées : {}; véhicules remis à DISPONIBLE : {}",
                reservationsTerminees, vehiculesRendusDisponibles);
    }

    private boolean estEchue(Reservation reservation, LocalDate aujourdhui) {
        return reservation.getStatut() == StatutReservation.CONFIRMEE
                && reservation.getDateFin().isBefore(aujourdhui);
    }

    private boolean estEnCours(Reservation reservation, LocalDate aujourdhui) {
        return reservation.getStatut() == StatutReservation.CONFIRMEE
                && !reservation.getDateDebut().isAfter(aujourdhui)
                && !reservation.getDateFin().isBefore(aujourdhui);
    }
}
