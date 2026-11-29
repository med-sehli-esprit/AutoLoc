package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.dto.request.EquipementRequestDTO;
import tn.esprit.autoloc.dto.response.EquipementResponseDTO;

@Component
public class EquipementMapper {
    public Equipement toEntity(EquipementRequestDTO request) {
        Equipement equipement = new Equipement();
        equipement.setLibelle(request.libelle());
        return equipement;
    }

    public EquipementResponseDTO toResponse(Equipement equipement) {
        return new EquipementResponseDTO(equipement.getIdEquipement(), equipement.getLibelle());
    }
}
