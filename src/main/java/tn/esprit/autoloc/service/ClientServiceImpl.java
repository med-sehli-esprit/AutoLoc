package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.request.ClientRequestDTO;
import tn.esprit.autoloc.dto.response.ClientResponseDTO;
import tn.esprit.autoloc.exception.DuplicateResourceException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ClientMapper;
import tn.esprit.autoloc.repository.IClientRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientServiceImpl implements IClientService {

    private final IClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Override
    @Transactional
    public ClientResponseDTO create(ClientRequestDTO request) {
        verifyUniqueFields(request, null);
        Client client = clientMapper.toEntity(request);
        if (client.getDateInscription() == null) {
            client.setDateInscription(LocalDate.now());
        }
        return clientMapper.toResponse(clientRepository.save(client));
    }

    @Override
    @Transactional
    public ClientResponseDTO update(Long id, ClientRequestDTO request) {
        Client existing = findEntityById(id);
        verifyUniqueFields(request, existing);
        existing.setNom(request.nom());
        existing.setPrenom(request.prenom());
        existing.setEmail(request.email());
        existing.setTelephone(request.telephone());
        existing.setNumPermis(request.numPermis());
        if (request.dateInscription() != null) {
            existing.setDateInscription(request.dateInscription());
        }
        return clientMapper.toResponse(clientRepository.save(existing));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        clientRepository.delete(findEntityById(id));
    }

    @Override
    public ClientResponseDTO findById(Long id) {
        return clientMapper.toResponse(findEntityById(id));
    }

    @Override
    public ClientResponseDTO findByEmail(String email) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable : email=" + email));
        return clientMapper.toResponse(client);
    }

    @Override
    public List<ClientResponseDTO> findAll() {
        return clientRepository.findAll().stream().map(clientMapper::toResponse).toList();
    }

    private Client findEntityById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable : id=" + id));
    }

    private void verifyUniqueFields(ClientRequestDTO request, Client existing) {
        if ((existing == null || !existing.getEmail().equals(request.email()))
                && clientRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email déjà utilisé : " + request.email());
        }
        if ((existing == null || !existing.getNumPermis().equals(request.numPermis()))
                && clientRepository.existsByNumPermis(request.numPermis())) {
            throw new DuplicateResourceException("Numéro de permis déjà utilisé : " + request.numPermis());
        }
    }
}
