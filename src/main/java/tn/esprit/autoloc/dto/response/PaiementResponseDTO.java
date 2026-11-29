package tn.esprit.autoloc.dto.response;

import tn.esprit.autoloc.domain.ModePaiement;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PaiementResponseDTO(Long idPaiement, BigDecimal montant, LocalDate datePaiement,
                                 ModePaiement modePaiement, Long contratId) {
}
