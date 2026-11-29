// ReservationServiceImpl.java
package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.request.ContratRequestDTO;
import tn.esprit.autoloc.dto.request.ReservationRequestDTO;
import tn.esprit.autoloc.dto.request.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.dto.response.ReservationResponseDTO;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.exception.BusinessRuleException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final ReservationMapper reservationMapper;
    private final IContratRepository contratRepository;
    private final ContratMapper contratMapper;
    private final ContratMontantCalculator contratMontantCalculator;

    @Override
    @Transactional
    public ReservationResponseDTO create(ReservationRequestDTO request) {
        Reservation reservation = reservationMapper.toEntity(request);
        lierClient(reservation, findClient(request.clientId()));
        reservation.setVehicule(findVehicule(request.vehiculeId()));
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationResponseDTO update(Long id, ReservationRequestDTO request) {
        Reservation reservation = findEntityById(id);
        reservation.setDateDebut(request.dateDebut());
        reservation.setDateFin(request.dateFin());
        reservation.setStatut(request.statut());
        lierClient(reservation, findClient(request.clientId()));
        reservation.setVehicule(findVehicule(request.vehiculeId()));
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        reservationRepository.delete(findEntityById(id));
    }

    @Override
    public ReservationResponseDTO findById(Long id) {
        return reservationMapper.toResponse(findEntityById(id));
    }

    @Override
    public List<ReservationResponseDTO> findAll() {
        return reservationRepository.findAll().stream().map(reservationMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        List<Client> clients = clientRepository.findByNomAndPrenom(nom, prenom);
        if (clients.isEmpty()) {
            throw new ResourceNotFoundException("Aucun client trouvé pour ce nom et prénom");
        }
        if (clients.size() > 1) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Plusieurs clients correspondent ; veuillez préciser le client");
        }

        Reservation reservation = findEntityById(idReservation);
        Client client = clients.get(0);
        lierClient(reservation, client);
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        Client client = findClient(requestDTO.idClient());
        Vehicule vehicule = findVehicule(requestDTO.idVehicule());
        BigDecimal montantTotal = contratMontantCalculator.calculerMontant(
                requestDTO.dateDebut(), requestDTO.dateFin(), vehicule.getTarifJournalier());

        Reservation reservation = reservationMapper.toEntity(new ReservationRequestDTO(
                requestDTO.dateDebut(), requestDTO.dateFin(), StatutReservation.CONFIRMEE,
                requestDTO.idClient(), requestDTO.idVehicule()));
        lierClient(reservation, client);
        reservation.setVehicule(vehicule);
        Reservation reservationEnregistree = reservationRepository.save(reservation);

        Contrat contrat = contratMapper.toEntity(new ContratRequestDTO(requestDTO.dateSignature(),
                montantTotal, true, reservationEnregistree.getIdReservation()));
        contrat.setReservation(reservationEnregistree);
        Contrat contratEnregistre = contratRepository.save(contrat);
        reservationEnregistree.setContrat(contratEnregistre);
        return reservationMapper.toResponse(reservationEnregistree);
    }

    private Reservation findEntityById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable : id=" + id));
    }

    private Client findClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable : id=" + id));
    }

    private Vehicule findVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable : id=" + id));
    }

    private void lierClient(Reservation reservation, Client client) {
        Client ancienClient = reservation.getClient();
        if (ancienClient != null && ancienClient != client) {
            ancienClient.getReservations().remove(reservation);
        }
        reservation.setClient(client);
        if (!client.getReservations().contains(reservation)) {
            client.getReservations().add(reservation);
        }
    }
}
