package tn.esprit.autoloc.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ClientRequestDTO(
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 50, message = "Le nom ne doit pas dépasser 50 caractères") String nom,
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 50, message = "Le prénom ne doit pas dépasser 50 caractères") String prenom,
        @NotBlank(message = "L'adresse e-mail est obligatoire") @Email(message = "L'adresse e-mail est invalide") @Size(max = 100, message = "L'adresse e-mail ne doit pas dépasser 100 caractères") String email,
        @Pattern(regexp = "^[0-9+ ]{8,15}$", message = "Le téléphone doit contenir 8 à 15 chiffres, espaces ou signes +")
        @Size(max = 20, message = "Le téléphone ne doit pas dépasser 20 caractères") String telephone,
        @NotBlank(message = "Le numéro de permis est obligatoire") @Size(max = 30, message = "Le numéro de permis ne doit pas dépasser 30 caractères") String numPermis,
        @PastOrPresent(message = "La date d'inscription ne peut pas être dans le futur") LocalDate dateInscription) {
}
