package tn.esprit.autoloc.dto.response;

import java.time.LocalDate;

public record ClientResponseDTO(Long idClient, String nom, String prenom, String email,
                               String telephone, String numPermis, LocalDate dateInscription) {
}
