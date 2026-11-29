package tn.esprit.autoloc.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.request.AgenceRequestDTO;
import tn.esprit.autoloc.dto.response.AgenceResponseDTO;
import tn.esprit.autoloc.exception.ErrorResponse;
import tn.esprit.autoloc.service.IAgenceService;

import java.util.List;

@RestController
@RequestMapping("/api/agences")
@RequiredArgsConstructor
@Tag(name = "Agences", description = "Gestion des agences de location")
public class AgenceController {

    private final IAgenceService agenceService;

    @GetMapping
    @Operation(summary = "Lister les agences", description = "Retourne toutes les agences enregistrées.")
    @ApiResponse(responseCode = "200", description = "Liste des agences retournée",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = AgenceResponseDTO.class))))
    public List<AgenceResponseDTO> findAll() {
        return agenceService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une agence", description = "Retourne l'agence correspondant à l'identifiant fourni.")
    @ApiResponse(responseCode = "200", description = "Agence trouvée",
            content = @Content(schema = @Schema(implementation = AgenceResponseDTO.class)))
    @ApiResponse(responseCode = "404", description = "Agence introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public AgenceResponseDTO findById(@PathVariable Long id) {
        return agenceService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Créer une agence", description = "Enregistre une nouvelle agence.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = AgenceRequestDTO.class))))
    @ApiResponse(responseCode = "201", description = "Agence créée",
            content = @Content(schema = @Schema(implementation = AgenceResponseDTO.class)))
    @ApiResponse(responseCode = "400", description = "Données de l'agence invalides",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Conflit d'intégrité",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<AgenceResponseDTO> create(@Valid @RequestBody AgenceRequestDTO agence) {
        return ResponseEntity.status(HttpStatus.CREATED).body(agenceService.create(agence));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une agence", description = "Remplace les données de l'agence identifiée.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = AgenceRequestDTO.class))))
    @ApiResponse(responseCode = "200", description = "Agence modifiée",
            content = @Content(schema = @Schema(implementation = AgenceResponseDTO.class)))
    @ApiResponse(responseCode = "400", description = "Données de l'agence invalides",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Conflit d'intégrité",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Agence introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public AgenceResponseDTO update(@PathVariable Long id, @Valid @RequestBody AgenceRequestDTO agence) {
        return agenceService.update(id, agence);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une agence", description = "Supprime l'agence correspondant à l'identifiant fourni.")
    @ApiResponse(responseCode = "204", description = "Agence supprimée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        agenceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
