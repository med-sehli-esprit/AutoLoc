package tn.esprit.autoloc.dto.response;

import java.time.LocalDate;

public record MaintenanceResponseDTO(Long idMaintenance, LocalDate dateDebut, LocalDate dateFin,
                                    String description, Long vehiculeId) {
}
