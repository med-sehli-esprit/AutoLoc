package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.dto.request.ContratRequestDTO;
import tn.esprit.autoloc.dto.response.ContratDTO;

@Component
public class ContratMapper {
    public Contrat toEntity(ContratRequestDTO request) {
        Contrat contrat = new Contrat();
        contrat.setDateSignature(request.dateSignature());
        contrat.setMontantTotal(request.montantTotal());
        contrat.setValide(request.valide());
        return contrat;
    }

    public ContratDTO toResponse(Contrat contrat) {
        Long reservationId = contrat.getReservation() == null ? null : contrat.getReservation().getIdReservation();
        return new ContratDTO(contrat.getIdContrat(), contrat.getDateSignature(),
                contrat.getMontantTotal(), contrat.isValide(), reservationId);
    }
}
