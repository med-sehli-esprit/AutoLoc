// IEmployeService.java
package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.request.EmployeRequestDTO;
import tn.esprit.autoloc.dto.response.EmployeResponseDTO;

import java.util.List;

public interface IEmployeService {

    EmployeResponseDTO create(EmployeRequestDTO employe);

    EmployeResponseDTO update(Long id, EmployeRequestDTO employe);

    void delete(Long id);

    EmployeResponseDTO findById(Long id);

    List<EmployeResponseDTO> findAll();
}
