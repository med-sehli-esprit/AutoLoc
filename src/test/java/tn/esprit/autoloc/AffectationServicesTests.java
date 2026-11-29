package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.request.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.exception.BusinessRuleException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.MaintenanceMapper;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.ContratMontantCalculator;
import tn.esprit.autoloc.service.ContratServiceImpl;
import tn.esprit.autoloc.service.ReservationServiceImpl;
import tn.esprit.autoloc.service.VehiculeServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AffectationServicesTests {
    @Mock
    private IReservationRepository reservationRepository;
    @Mock
    private IClientRepository clientRepository;
    @Mock
    private IVehiculeRepository vehiculeRepository;
    @Mock
    private IAgenceRepository agenceRepository;
    @Mock
    private IContratRepository contratRepository;
    @Mock
    private IEquipementRepository equipementRepository;
    @Mock
    private IMaintenanceRepository maintenanceRepository;

    private ReservationServiceImpl reservationService;
    private VehiculeServiceImpl vehiculeService;
    private ContratServiceImpl contratService;

    @BeforeEach
    void setUp() {
        ContratMontantCalculator calculator = new ContratMontantCalculator();
        reservationService = new ReservationServiceImpl(reservationRepository, clientRepository,
                vehiculeRepository, new ReservationMapper(), contratRepository, new ContratMapper(), calculator);
        vehiculeService = new VehiculeServiceImpl(vehiculeRepository, agenceRepository,
                new VehiculeMapper(), equipementRepository, maintenanceRepository, new MaintenanceMapper());
        contratService = new ContratServiceImpl(contratRepository, reservationRepository,
                new ContratMapper(), calculator);
    }

    @Test
    void affectReservationToUniqueClientSynchronizesTheClientCollection() {
        Client client = client(2L, "Amine", "Ben Ali");
        Reservation reservation = reservation(11L, null);
        when(clientRepository.findByNomAndPrenom("Ben Ali", "Amine")).thenReturn(List.of(client));
        when(reservationRepository.findById(11L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        var response = reservationService.affecterReservationAClient(11L, "Ben Ali", "Amine");

        assertEquals(2L, response.clientId());
        assertTrue(client.getReservations().contains(reservation));
        assertEquals(client, reservation.getClient());
    }

    @Test
    void affectReservationRejectsAmbiguousClientNames() {
        when(clientRepository.findByNomAndPrenom("Ben Ali", "Amine"))
                .thenReturn(List.of(client(2L, "Amine", "Ben Ali"), client(3L, "Amine", "Ben Ali")));

        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> reservationService.affecterReservationAClient(11L, "Ben Ali", "Amine"));

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
    }

    @Test
    void affectReservationReturnsNotFoundWhenClientDoesNotExist() {
        when(clientRepository.findByNomAndPrenom("Absent", "Personne")).thenReturn(List.of());

        assertThrows(ResourceNotFoundException.class,
                () -> reservationService.affecterReservationAClient(11L, "Absent", "Personne"));
    }

    @Test
    void affectVehicleToEquipmentIsIdempotentAndSynchronizesBothSides() {
        Vehicule vehicule = vehicle(20L, "TN-20");
        Equipement equipement = new Equipement();
        equipement.setIdEquipement(5L);
        equipement.setVehicules(new HashSet<>());
        when(vehiculeRepository.findById(20L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(5L)).thenReturn(Optional.of(equipement));
        when(vehiculeRepository.save(vehicule)).thenReturn(vehicule);

        var response = vehiculeService.affecterVehiculeAEquipement(20L, 5L);
        vehiculeService.affecterVehiculeAEquipement(20L, 5L);

        assertEquals(20L, response.idVehicule());
        assertEquals(1, vehicule.getEquipements().size());
        assertTrue(equipement.getVehicules().contains(vehicule));
        verify(vehiculeRepository).save(vehicule);
    }

    @Test
    void affectVehicleToEquipmentReturnsNotFoundForMissingEquipment() {
        when(vehiculeRepository.findById(20L)).thenReturn(Optional.of(vehicle(20L, "TN-20")));
        when(equipementRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> vehiculeService.affecterVehiculeAEquipement(20L, 5L));
    }

    @Test
    void affectMaintenanceCreatesTodayRecordWithoutChangingVehicleStatus() {
        Vehicule vehicule = vehicle(20L, "TN-20");
        vehicule.setStatut(StatutVehicule.LOUE);
        when(vehiculeRepository.findByImmatriculation("TN-20")).thenReturn(Optional.of(vehicule));
        when(maintenanceRepository.save(any(Maintenance.class))).thenAnswer(invocation -> invocation.getArgument(0));
        LocalDate today = LocalDate.now();

        var response = vehiculeService.affecterMaintenanceAvehicule("Révision", "TN-20");

        var maintenanceCaptor = org.mockito.ArgumentCaptor.forClass(Maintenance.class);
        verify(maintenanceRepository).save(maintenanceCaptor.capture());
        Maintenance maintenance = maintenanceCaptor.getValue();
        assertEquals(today, maintenance.getDateDebut());
        assertNull(maintenance.getDateFin());
        assertEquals("Révision", maintenance.getDescription());
        assertEquals(vehicule, maintenance.getVehicule());
        assertEquals(StatutVehicule.LOUE, vehicule.getStatut());
        assertEquals(20L, response.idVehicule());
    }

    @Test
    void affectMaintenanceReturnsNotFoundForUnknownRegistration() {
        when(vehiculeRepository.findByImmatriculation("MISSING")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> vehiculeService.affecterMaintenanceAvehicule("Révision", "MISSING"));
    }

    @Test
    void affectContractCalculatesAmountAndConfirmsReservation() {
        Vehicule vehicule = vehicle(20L, "TN-20");
        vehicule.setTarifJournalier(new BigDecimal("100.50"));
        Reservation reservation = reservation(11L, null);
        reservation.setVehicule(vehicule);
        when(reservationRepository.findByDateDebutAndDateFin(LocalDate.parse("2026-12-01"),
                LocalDate.parse("2026-12-04"))).thenReturn(List.of(reservation));
        when(contratRepository.save(any(Contrat.class))).thenAnswer(invocation -> {
            Contrat contrat = invocation.getArgument(0);
            contrat.setIdContrat(30L);
            return contrat;
        });
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        var response = contratService.affecterContratAReservation(LocalDate.parse("2026-11-29"),
                LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-04"));

        assertEquals(new BigDecimal("301.50"), response.montantTotal());
        assertTrue(response.valide());
        assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut());
        assertEquals(30L, reservation.getContrat().getIdContrat());
    }

    @Test
    void affectContractRejectsMissingAndAmbiguousReservationsAndInvalidDates() {
        LocalDate debut = LocalDate.parse("2026-12-01");
        LocalDate fin = LocalDate.parse("2026-12-04");
        when(reservationRepository.findByDateDebutAndDateFin(debut, fin)).thenReturn(List.of());
        assertThrows(ResourceNotFoundException.class,
                () -> contratService.affecterContratAReservation(LocalDate.now(), debut, fin));

        Reservation first = reservation(11L, null);
        Reservation second = reservation(12L, null);
        when(reservationRepository.findByDateDebutAndDateFin(debut, fin)).thenReturn(List.of(first, second));
        BusinessRuleException ambiguity = assertThrows(BusinessRuleException.class,
                () -> contratService.affecterContratAReservation(LocalDate.now(), debut, fin));
        assertEquals(HttpStatus.CONFLICT, ambiguity.getStatus());

        Vehicule vehicule = vehicle(20L, "TN-20");
        first.setVehicule(vehicule);
        when(reservationRepository.findByDateDebutAndDateFin(debut, debut)).thenReturn(List.of(first));
        BusinessRuleException dates = assertThrows(BusinessRuleException.class,
                () -> contratService.affecterContratAReservation(LocalDate.now(), debut, debut));
        assertEquals(HttpStatus.BAD_REQUEST, dates.getStatus());
    }

    @Test
    void affectContractRejectsReservationThatAlreadyHasAContract() {
        LocalDate debut = LocalDate.parse("2026-12-01");
        LocalDate fin = LocalDate.parse("2026-12-04");
        Reservation reservation = reservation(11L, null);
        reservation.setContrat(new Contrat());
        when(reservationRepository.findByDateDebutAndDateFin(debut, fin)).thenReturn(List.of(reservation));

        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> contratService.affecterContratAReservation(LocalDate.now(), debut, fin));

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
    }

    @Test
    void createReservationWithContractPersistsBothAndReturnsContractSummary() {
        Client client = client(2L, "Amine", "Ben Ali");
        Vehicule vehicule = vehicle(20L, "TN-20");
        vehicule.setTarifJournalier(new BigDecimal("50.00"));
        ReservationWithContratRequestDTO request = combinedRequest();
        when(clientRepository.findById(2L)).thenReturn(Optional.of(client));
        when(vehiculeRepository.findById(20L)).thenReturn(Optional.of(vehicule));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation reservation = invocation.getArgument(0);
            reservation.setIdReservation(11L);
            return reservation;
        });
        when(contratRepository.save(any(Contrat.class))).thenAnswer(invocation -> {
            Contrat contrat = invocation.getArgument(0);
            contrat.setIdContrat(30L);
            return contrat;
        });

        var response = reservationService.creerReservationEtContratAssocie(request);

        assertEquals(11L, response.idReservation());
        assertEquals(30L, response.idContrat());
        assertEquals(new BigDecimal("100.00"), response.montantTotal());
        assertEquals(StatutReservation.CONFIRMEE, response.statut());
        assertEquals(1, client.getReservations().size());
    }

    @Test
    void createReservationWithContractPropagatesContractFailureWithinTransaction() throws Exception {
        Client client = client(2L, "Amine", "Ben Ali");
        Vehicule vehicule = vehicle(20L, "TN-20");
        when(clientRepository.findById(2L)).thenReturn(Optional.of(client));
        when(vehiculeRepository.findById(20L)).thenReturn(Optional.of(vehicule));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation reservation = invocation.getArgument(0);
            reservation.setIdReservation(11L);
            return reservation;
        });
        when(contratRepository.save(any(Contrat.class))).thenThrow(new IllegalStateException("échec contrat"));

        assertThrows(IllegalStateException.class,
                () -> reservationService.creerReservationEtContratAssocie(combinedRequest()));
        verify(reservationRepository).save(any(Reservation.class));
        verify(contratRepository).save(any(Contrat.class));
        assertTrue(ReservationServiceImpl.class
                .getMethod("creerReservationEtContratAssocie", ReservationWithContratRequestDTO.class)
                .isAnnotationPresent(Transactional.class));
    }

    @Test
    void createReservationWithContractReturnsNotFoundForUnknownClient() {
        when(clientRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> reservationService.creerReservationEtContratAssocie(combinedRequest()));
        verify(vehiculeRepository, never()).findById(20L);
    }

    private Client client(Long id, String prenom, String nom) {
        Client client = new Client();
        client.setIdClient(id);
        client.setPrenom(prenom);
        client.setNom(nom);
        client.setReservations(new ArrayList<>());
        return client;
    }

    private Vehicule vehicle(Long id, String immatriculation) {
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(id);
        vehicule.setImmatriculation(immatriculation);
        vehicule.setTarifJournalier(new BigDecimal("100.00"));
        vehicule.setEquipements(new HashSet<>());
        return vehicule;
    }

    private Reservation reservation(Long id, Client client) {
        Reservation reservation = new Reservation();
        reservation.setIdReservation(id);
        reservation.setDateDebut(LocalDate.parse("2026-12-01"));
        reservation.setDateFin(LocalDate.parse("2026-12-04"));
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        reservation.setClient(client);
        return reservation;
    }

    private ReservationWithContratRequestDTO combinedRequest() {
        return new ReservationWithContratRequestDTO(2L, 20L, LocalDate.parse("2026-12-01"),
                LocalDate.parse("2026-12-03"), LocalDate.parse("2026-11-29"));
    }
}
