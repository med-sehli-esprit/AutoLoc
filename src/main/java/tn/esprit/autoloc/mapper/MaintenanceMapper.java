package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.dto.request.MaintenanceRequestDTO;
import tn.esprit.autoloc.dto.response.MaintenanceResponseDTO;

@Component
public class MaintenanceMapper {
    public Maintenance toEntity(MaintenanceRequestDTO request) {
        Maintenance maintenance = new Maintenance();
        maintenance.setDateDebut(request.dateDebut());
        maintenance.setDateFin(request.dateFin());
        maintenance.setDescription(request.description());
        return maintenance;
    }

    public MaintenanceResponseDTO toResponse(Maintenance maintenance) {
        Long vehiculeId = maintenance.getVehicule() == null ? null : maintenance.getVehicule().getIdVehicule();
        return new MaintenanceResponseDTO(maintenance.getIdMaintenance(), maintenance.getDateDebut(),
                maintenance.getDateFin(), maintenance.getDescription(), vehiculeId);
    }
}
