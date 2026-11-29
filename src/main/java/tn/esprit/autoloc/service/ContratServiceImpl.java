// ContratServiceImpl.java
package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.dto.request.ContratRequestDTO;
import tn.esprit.autoloc.dto.response.ContratDTO;
import tn.esprit.autoloc.exception.BusinessRuleException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.util.List;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;
    private final ContratMontantCalculator contratMontantCalculator;

    @Override
    @Transactional
    public ContratDTO create(ContratRequestDTO request) {
        Contrat contrat = contratMapper.toEntity(request);
        Reservation reservation = findReservation(request.reservationId());
        contrat.setReservation(reservation);
        Contrat saved = contratRepository.save(contrat);
        reservation.setContrat(saved);
        return contratMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ContratDTO update(Long id, ContratRequestDTO request) {
        Contrat contrat = findEntityById(id);
        Reservation ancienneReservation = contrat.getReservation();
        Reservation nouvelleReservation = findReservation(request.reservationId());
        contrat.setDateSignature(request.dateSignature());
        contrat.setMontantTotal(request.montantTotal());
        contrat.setValide(request.valide());
        contrat.setReservation(nouvelleReservation);
        Contrat saved = contratRepository.save(contrat);
        if (ancienneReservation != null && ancienneReservation != nouvelleReservation
                && ancienneReservation.getContrat() == contrat) {
            ancienneReservation.setContrat(null);
        }
        nouvelleReservation.setContrat(saved);
        return contratMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        contratRepository.delete(findEntityById(id));
    }

    @Override
    public ContratDTO findById(Long id) {
        return contratMapper.toResponse(findEntityById(id));
    }

    @Override
    public List<ContratDTO> findAll() {
        return contratRepository.findAll().stream().map(contratMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        List<Reservation> reservations = reservationRepository.findByDateDebutAndDateFin(dateDebut, dateFin);
        if (reservations.isEmpty()) {
            throw new ResourceNotFoundException("Aucune réservation ne correspond à ces dates");
        }
        if (reservations.size() > 1) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Plusieurs réservations correspondent à ces dates");
        }

        Reservation reservation = reservations.get(0);
        if (reservation.getContrat() != null) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Un contrat est déjà associé à cette réservation");
        }
        java.math.BigDecimal montantTotal = contratMontantCalculator.calculerMontant(
                dateDebut, dateFin, reservation.getVehicule().getTarifJournalier());
        Contrat contrat = contratMapper.toEntity(new ContratRequestDTO(dateSignature, montantTotal,
                true, reservation.getIdReservation()));
        contrat.setReservation(reservation);
        Contrat contratEnregistre = contratRepository.save(contrat);
        reservation.setContrat(contratEnregistre);
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservationRepository.save(reservation);
        return contratMapper.toResponse(contratEnregistre);
    }

    private Contrat findEntityById(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat introuvable : id=" + id));
    }

    private Reservation findReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable : id=" + id));
    }
}
