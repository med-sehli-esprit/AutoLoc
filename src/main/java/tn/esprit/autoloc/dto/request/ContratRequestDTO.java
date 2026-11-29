package tn.esprit.autoloc.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContratRequestDTO(
        @NotNull(message = "La date de signature est obligatoire") LocalDate dateSignature,
        @NotNull(message = "Le montant total est obligatoire") @Positive(message = "Le montant total doit être positif") BigDecimal montantTotal,
        boolean valide,
        @NotNull(message = "L'identifiant de la réservation est obligatoire") @Positive(message = "L'identifiant de la réservation doit être positif") Long reservationId) {
}
