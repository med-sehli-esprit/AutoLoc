package tn.esprit.autoloc.dto.response;

import tn.esprit.autoloc.domain.RoleEmploye;

public record EmployeResponseDTO(Long idEmploye, String nom, String prenom, RoleEmploye role, Long agenceId) {
}
