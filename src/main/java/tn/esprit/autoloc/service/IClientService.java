package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.request.ClientRequestDTO;
import tn.esprit.autoloc.dto.response.ClientResponseDTO;

import java.util.List;

public interface IClientService {

    ClientResponseDTO create(ClientRequestDTO client);

    ClientResponseDTO update(Long id, ClientRequestDTO client);

    void delete(Long id);

    ClientResponseDTO findById(Long id);

    ClientResponseDTO findByEmail(String email);

    List<ClientResponseDTO> findAll();
}
