package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.dto.request.EmployeRequestDTO;
import tn.esprit.autoloc.dto.response.EmployeResponseDTO;

@Component
public class EmployeMapper {
    public Employe toEntity(EmployeRequestDTO request) {
        Employe employe = new Employe();
        employe.setNom(request.nom());
        employe.setPrenom(request.prenom());
        employe.setRole(request.role());
        return employe;
    }

    public EmployeResponseDTO toResponse(Employe employe) {
        Long agenceId = employe.getAgence() == null ? null : employe.getAgence().getIdAgence();
        return new EmployeResponseDTO(employe.getIdEmploye(), employe.getNom(), employe.getPrenom(),
                employe.getRole(), agenceId);
    }
}
