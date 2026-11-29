package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.dto.response.ContratDTO;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private static final ZoneId ZONE_TUNIS = ZoneId.of("Africa/Tunis");
    private static final List<StatutReservation> STATUTS_EXCLUS =
            List.of(StatutReservation.ANNULEE, StatutReservation.TERMINEE);

    private final IContratRepository contratRepository;
    private final ContratMapper contratMapper;

    @Scheduled(cron = "0 0 7 * * *", zone = "Africa/Tunis")
    @Transactional(readOnly = true)
    public void verifierContratsArrivantAEcheance() {
        identifierContratsArrivantAEcheance(LocalDate.now(ZONE_TUNIS));
    }

    @Transactional(readOnly = true)
    public List<ContratDTO> identifierContratsArrivantAEcheance(LocalDate aujourdhui) {
        LocalDate dansDeuxJours = aujourdhui.plusDays(2);
        List<Contrat> contrats = contratRepository.findContratsArrivantAEcheance(
                aujourdhui, dansDeuxJours, STATUTS_EXCLUS);

        log.info("Nombre de contrats arrivant à échéance dans les 48 heures : {}", contrats.size());
        for (Contrat contrat : contrats) {
            log.info("Contrat à échéance : idContrat={}, idReservation={}, dateFin={}",
                    contrat.getIdContrat(), contrat.getReservation().getIdReservation(),
                    contrat.getReservation().getDateFin());
        }

        return contrats.stream().map(contratMapper::toResponse).toList();
    }
}
