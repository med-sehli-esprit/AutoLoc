package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.response.ContratDTO;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.service.ContratSchedulerService;
import tn.esprit.autoloc.service.VehiculeSchedulerService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class SchedulerServicesTests {

    @Mock
    private IContratRepository contratRepository;
    @Mock
    private IReservationRepository reservationRepository;

    private ContratSchedulerService contratSchedulerService;
    private VehiculeSchedulerService vehiculeSchedulerService;

    @BeforeEach
    void setUp() {
        contratSchedulerService = new ContratSchedulerService(contratRepository, new ContratMapper());
        vehiculeSchedulerService = new VehiculeSchedulerService(reservationRepository);
    }

    @Test
    void identifiesContractsEndingWithinTwoDaysAndReturnsDtos() {
        LocalDate today = LocalDate.of(2026, 11, 29);
        Reservation reservation = reservation(14L, LocalDate.of(2026, 11, 25),
                LocalDate.of(2026, 11, 30), StatutReservation.CONFIRMEE, vehicle(8L, StatutVehicule.LOUE));
        Contrat contract = contract(5L, reservation);
        when(contratRepository.findContratsArrivantAEcheance(any(), any(), any()))
                .thenReturn(List.of(contract));

        List<ContratDTO> result = contratSchedulerService.identifierContratsArrivantAEcheance(today);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).idContrat());
        assertEquals(14L, result.get(0).reservationId());
        assertEquals(LocalDate.of(2026, 11, 30), reservation.getDateFin());
        verify(contratRepository).findContratsArrivantAEcheance(today, today.plusDays(2),
                List.of(StatutReservation.ANNULEE, StatutReservation.TERMINEE));
    }

    @Test
    void contractSchedulerUsesSevenAmCronInTunisZone() {
        verifierCron(ContratSchedulerService.class, "verifierContratsArrivantAEcheance", "0 0 7 * * *",
                LocalDateTime.of(2026, 11, 29, 7, 0));
    }

    @Test
    void expiredConfirmedReservationAndRentedVehicleAreCompletedAndReleased() {
        LocalDate today = LocalDate.of(2026, 11, 29);
        Vehicule vehicle = vehicle(8L, StatutVehicule.LOUE);
        Reservation expired = reservation(14L, today.minusDays(3), today.minusDays(1),
                StatutReservation.CONFIRMEE, vehicle);
        when(reservationRepository.findConfirmedExpiredOrOngoingWithVehicle(StatutReservation.CONFIRMEE, today))
                .thenReturn(List.of(expired));

        vehiculeSchedulerService.terminerLocationsEchues(today);

        assertEquals(StatutReservation.TERMINEE, expired.getStatut());
        assertEquals(StatutVehicule.DISPONIBLE, vehicle.getStatut());
    }

    @Test
    void vehicleUnderMaintenanceRemainsUnderMaintenance() {
        LocalDate today = LocalDate.of(2026, 11, 29);
        Vehicule vehicle = vehicle(8L, StatutVehicule.MAINTENANCE);
        Reservation expired = reservation(14L, today.minusDays(3), today.minusDays(1),
                StatutReservation.CONFIRMEE, vehicle);
        when(reservationRepository.findConfirmedExpiredOrOngoingWithVehicle(StatutReservation.CONFIRMEE, today))
                .thenReturn(List.of(expired));

        vehiculeSchedulerService.terminerLocationsEchues(today);

        assertEquals(StatutReservation.TERMINEE, expired.getStatut());
        assertEquals(StatutVehicule.MAINTENANCE, vehicle.getStatut());
    }

    @Test
    void vehicleWithAnotherConfirmedReservationInProgressIsNotReleased() {
        LocalDate today = LocalDate.of(2026, 11, 29);
        Vehicule vehicle = vehicle(8L, StatutVehicule.LOUE);
        Reservation expired = reservation(14L, today.minusDays(3), today.minusDays(1),
                StatutReservation.CONFIRMEE, vehicle);
        Reservation active = reservation(15L, today.minusDays(1), today.plusDays(1),
                StatutReservation.CONFIRMEE, vehicle);
        when(reservationRepository.findConfirmedExpiredOrOngoingWithVehicle(StatutReservation.CONFIRMEE, today))
                .thenReturn(List.of(expired, active));

        vehiculeSchedulerService.terminerLocationsEchues(today);

        assertEquals(StatutReservation.TERMINEE, expired.getStatut());
        assertEquals(StatutReservation.CONFIRMEE, active.getStatut());
        assertEquals(StatutVehicule.LOUE, vehicle.getStatut());
    }

    @Test
    void runningTheVehicleSchedulerTwiceDoesNotRepeatChanges() {
        LocalDate today = LocalDate.of(2026, 11, 29);
        Vehicule vehicle = org.mockito.Mockito.spy(vehicle(8L, StatutVehicule.LOUE));
        Reservation expired = org.mockito.Mockito.spy(reservation(14L, today.minusDays(3), today.minusDays(1),
                StatutReservation.CONFIRMEE, vehicle));
        when(reservationRepository.findConfirmedExpiredOrOngoingWithVehicle(StatutReservation.CONFIRMEE, today))
                .thenAnswer(invocation -> expired.getStatut() == StatutReservation.CONFIRMEE
                        ? List.of(expired) : List.of());

        vehiculeSchedulerService.terminerLocationsEchues(today);
        vehiculeSchedulerService.terminerLocationsEchues(today);

        verify(expired, times(1)).setStatut(StatutReservation.TERMINEE);
        verify(vehicle, times(1)).setStatut(StatutVehicule.DISPONIBLE);
    }

    @Test
    void vehicleSchedulerUsesOneAmCronInTunisZone() {
        verifierCron(VehiculeSchedulerService.class, "terminerLocationsEchuesChaqueJour", "0 0 1 * * *",
                LocalDateTime.of(2026, 11, 29, 1, 0));
    }

    private void verifierCron(Class<?> serviceType, String methodName, String expectedCron,
                              LocalDateTime expectedNextRun) {
        try {
            Scheduled scheduled = serviceType.getMethod(methodName).getAnnotation(Scheduled.class);
            assertNotNull(scheduled);
            assertEquals(expectedCron, scheduled.cron());
            assertEquals("Africa/Tunis", scheduled.zone());

            ZoneId zone = ZoneId.of("Africa/Tunis");
            ZonedDateTime after = LocalDateTime.of(2026, 11, 29, 0, 0).atZone(zone);
            ZonedDateTime nextRun = CronExpression.parse(scheduled.cron()).next(after);
            assertNotNull(nextRun);
            assertEquals(expectedNextRun.atZone(zone), nextRun);
        } catch (NoSuchMethodException exception) {
            throw new AssertionError("Méthode planifiée introuvable : " + methodName, exception);
        }
    }

    private Contrat contract(Long id, Reservation reservation) {
        Contrat contract = new Contrat();
        contract.setIdContrat(id);
        contract.setDateSignature(LocalDate.of(2026, 11, 20));
        contract.setMontantTotal(new BigDecimal("100.00"));
        contract.setValide(true);
        contract.setReservation(reservation);
        return contract;
    }

    private Reservation reservation(Long id, LocalDate start, LocalDate end,
                                    StatutReservation status, Vehicule vehicle) {
        Reservation reservation = new Reservation();
        reservation.setIdReservation(id);
        reservation.setDateDebut(start);
        reservation.setDateFin(end);
        reservation.setStatut(status);
        reservation.setVehicule(vehicle);
        return reservation;
    }

    private Vehicule vehicle(Long id, StatutVehicule status) {
        Vehicule vehicle = new Vehicule();
        vehicle.setIdVehicule(id);
        vehicle.setStatut(status);
        return vehicle;
    }
}
