package tn.esprit.autoloc.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record EquipementRequestDTO(
        @NotBlank(message = "Le libellé est obligatoire") @Size(max = 100, message = "Le libellé ne doit pas dépasser 100 caractères") String libelle,
        @NotNull(message = "La liste des identifiants de véhicules est obligatoire") Set<@NotNull(message = "Un identifiant de véhicule ne peut pas être nul") @Positive(message = "Un identifiant de véhicule doit être positif") Long> vehiculeIds) {
}
