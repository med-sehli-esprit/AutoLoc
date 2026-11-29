package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.request.VehiculeRequestDTO;
import tn.esprit.autoloc.dto.response.VehiculeDTO;

@Component
public class VehiculeMapper {
    public Vehicule toEntity(VehiculeRequestDTO request) {
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation(request.immatriculation());
        vehicule.setMarque(request.marque());
        vehicule.setModele(request.modele());
        vehicule.setCategorie(request.categorie());
        vehicule.setTarifJournalier(request.tarifJournalier());
        vehicule.setStatut(request.statut());
        return vehicule;
    }

    public VehiculeDTO toResponse(Vehicule vehicule) {
        Long agenceId = vehicule.getAgence() == null ? null : vehicule.getAgence().getIdAgence();
        return new VehiculeDTO(vehicule.getIdVehicule(), vehicule.getImmatriculation(),
                vehicule.getMarque(), vehicule.getModele(), vehicule.getCategorie(),
                vehicule.getTarifJournalier(), vehicule.getStatut(), agenceId);
    }
}
