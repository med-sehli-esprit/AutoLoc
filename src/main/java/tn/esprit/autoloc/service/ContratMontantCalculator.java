package tn.esprit.autoloc.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class ContratMontantCalculator {

    public BigDecimal calculerMontant(LocalDate dateDebut, LocalDate dateFin, BigDecimal tarifJournalier) {
        if (dateDebut == null || dateFin == null || !dateFin.isAfter(dateDebut)) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                    "La date de fin doit être postérieure à la date de début");
        }
        long nombreDeJours = ChronoUnit.DAYS.between(dateDebut, dateFin);
        return tarifJournalier.multiply(BigDecimal.valueOf(nombreDeJours));
    }
}
