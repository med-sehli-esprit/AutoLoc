package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.dto.request.PaiementRequestDTO;
import tn.esprit.autoloc.dto.response.PaiementResponseDTO;

@Component
public class PaiementMapper {
    public Paiement toEntity(PaiementRequestDTO request) {
        Paiement paiement = new Paiement();
        paiement.setMontant(request.montant());
        paiement.setDatePaiement(request.datePaiement());
        paiement.setModePaiement(request.modePaiement());
        return paiement;
    }

    public PaiementResponseDTO toResponse(Paiement paiement) {
        Long contratId = paiement.getContrat() == null ? null : paiement.getContrat().getIdContrat();
        return new PaiementResponseDTO(paiement.getIdPaiement(), paiement.getMontant(),
                paiement.getDatePaiement(), paiement.getModePaiement(), contratId);
    }
}
