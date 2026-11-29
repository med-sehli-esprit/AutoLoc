package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.request.ClientRequestDTO;
import tn.esprit.autoloc.dto.response.ClientResponseDTO;

@Component
public class ClientMapper {
    public Client toEntity(ClientRequestDTO request) {
        Client client = new Client();
        client.setNom(request.nom());
        client.setPrenom(request.prenom());
        client.setEmail(request.email());
        client.setTelephone(request.telephone());
        client.setNumPermis(request.numPermis());
        client.setDateInscription(request.dateInscription());
        return client;
    }

    public ClientResponseDTO toResponse(Client client) {
        return new ClientResponseDTO(client.getIdClient(), client.getNom(), client.getPrenom(),
                client.getEmail(), client.getTelephone(), client.getNumPermis(), client.getDateInscription());
    }
}
