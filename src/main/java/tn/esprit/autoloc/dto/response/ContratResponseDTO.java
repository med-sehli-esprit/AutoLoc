package tn.esprit.autoloc.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContratResponseDTO(Long idContrat, LocalDate dateSignature, BigDecimal montantTotal,
                                 boolean valide, Long reservationId) {
}
