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
import tn.esprit.autoloc.dto.request.ClientRequestDTO;
import tn.esprit.autoloc.dto.response.ClientResponseDTO;
import tn.esprit.autoloc.exception.ErrorResponse;
import tn.esprit.autoloc.service.IClientService;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
@Tag(name = "Clients", description = "Gestion des clients de location")
public class ClientController {

    private final IClientService clientService;

    @GetMapping
    @Operation(summary = "Lister les clients", description = "Retourne tous les clients enregistrés.")
    @ApiResponse(responseCode = "200", description = "Liste des clients retournée",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ClientResponseDTO.class))))
    public List<ClientResponseDTO> findAll() {
        return clientService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un client", description = "Retourne le client correspondant à l'identifiant fourni.")
    @ApiResponse(responseCode = "200", description = "Client trouvé",
            content = @Content(schema = @Schema(implementation = ClientResponseDTO.class)))
    @ApiResponse(responseCode = "404", description = "Client introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ClientResponseDTO findById(@PathVariable Long id) {
        return clientService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Créer un client", description = "Enregistre un nouveau client.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = ClientRequestDTO.class))))
    @ApiResponse(responseCode = "201", description = "Client créé",
            content = @Content(schema = @Schema(implementation = ClientResponseDTO.class)))
    @ApiResponse(responseCode = "400", description = "Données du client invalides",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Adresse e-mail ou permis déjà utilisé",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<ClientResponseDTO> create(@Valid @RequestBody ClientRequestDTO client) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.create(client));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un client", description = "Modifie les informations du client identifié.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = ClientRequestDTO.class))))
    @ApiResponse(responseCode = "200", description = "Client modifié",
            content = @Content(schema = @Schema(implementation = ClientResponseDTO.class)))
    @ApiResponse(responseCode = "400", description = "Données du client invalides",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Adresse e-mail ou permis déjà utilisé",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Client introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ClientResponseDTO update(@PathVariable Long id, @Valid @RequestBody ClientRequestDTO client) {
        return clientService.update(id, client);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un client", description = "Supprime le client correspondant à l'identifiant fourni.")
    @ApiResponse(responseCode = "204", description = "Client supprimé")
    @ApiResponse(responseCode = "404", description = "Client introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        clientService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
