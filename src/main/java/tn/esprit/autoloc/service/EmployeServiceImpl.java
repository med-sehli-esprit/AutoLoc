// EmployeServiceImpl.java
package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.dto.request.EmployeRequestDTO;
import tn.esprit.autoloc.dto.response.EmployeResponseDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.EmployeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;
    private final IAgenceRepository agenceRepository;
    private final EmployeMapper employeMapper;

    @Override
    @Transactional
    public EmployeResponseDTO create(EmployeRequestDTO request) {
        Employe employe = employeMapper.toEntity(request);
        employe.setAgence(findAgence(request.agenceId()));
        return employeMapper.toResponse(employeRepository.save(employe));
    }

    @Override
    @Transactional
    public EmployeResponseDTO update(Long id, EmployeRequestDTO request) {
        Employe employe = findEntityById(id);
        employe.setNom(request.nom());
        employe.setPrenom(request.prenom());
        employe.setRole(request.role());
        employe.setAgence(findAgence(request.agenceId()));
        return employeMapper.toResponse(employeRepository.save(employe));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        employeRepository.delete(findEntityById(id));
    }

    @Override
    public EmployeResponseDTO findById(Long id) {
        return employeMapper.toResponse(findEntityById(id));
    }

    @Override
    public List<EmployeResponseDTO> findAll() {
        return employeRepository.findAll().stream().map(employeMapper::toResponse).toList();
    }

    private Employe findEntityById(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe introuvable : id=" + id));
    }

    private Agence findAgence(Long agenceId) {
        return agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable : id=" + agenceId));
    }
}
