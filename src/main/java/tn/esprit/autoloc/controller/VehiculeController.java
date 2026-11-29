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
import tn.esprit.autoloc.dto.request.VehiculeRequestDTO;
import tn.esprit.autoloc.dto.response.VehiculeDTO;
import tn.esprit.autoloc.exception.ErrorResponse;
import tn.esprit.autoloc.service.IVehiculeService;

import java.util.List;

@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
@Tag(name = "Véhicules", description = "Gestion des véhicules de location")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @GetMapping
    @Operation(summary = "Lister les véhicules", description = "Retourne tous les véhicules enregistrés.")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules retournée",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = VehiculeDTO.class))))
    public List<VehiculeDTO> findAll() {
        return vehiculeService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un véhicule", description = "Retourne le véhicule correspondant à l'identifiant fourni.")
    @ApiResponse(responseCode = "200", description = "Véhicule trouvé",
            content = @Content(schema = @Schema(implementation = VehiculeDTO.class)))
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public VehiculeDTO findById(@PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Créer un véhicule", description = "Enregistre un véhicule avec son agence référencée par identifiant.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = VehiculeRequestDTO.class))))
    @ApiResponse(responseCode = "201", description = "Véhicule créé",
            content = @Content(schema = @Schema(implementation = VehiculeDTO.class)))
    @ApiResponse(responseCode = "400", description = "Données du véhicule invalides",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Immatriculation déjà utilisée ou conflit d'intégrité",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Agence de rattachement introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<VehiculeDTO> create(@Valid @RequestBody VehiculeRequestDTO vehicule) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculeService.create(vehicule));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un véhicule", description = "Modifie le véhicule et son agence référencée par identifiant.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = VehiculeRequestDTO.class))))
    @ApiResponse(responseCode = "200", description = "Véhicule modifié",
            content = @Content(schema = @Schema(implementation = VehiculeDTO.class)))
    @ApiResponse(responseCode = "400", description = "Données du véhicule invalides",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Immatriculation déjà utilisée ou conflit d'intégrité",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Véhicule ou agence introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public VehiculeDTO update(@PathVariable Long id, @Valid @RequestBody VehiculeRequestDTO vehicule) {
        return vehiculeService.update(id, vehicule);
    }

    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    @Operation(summary = "Affecter un équipement à un véhicule",
            description = "Associe l'équipement au véhicule sans créer de doublon.")
    @ApiResponse(responseCode = "200", description = "Équipement affecté",
            content = @Content(schema = @Schema(implementation = VehiculeDTO.class)))
    @ApiResponse(responseCode = "400", description = "Identifiant invalide",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<VehiculeDTO> affecterEquipement(@PathVariable Long idVehicule,
                                                          @PathVariable Long idEquipement) {
        return ResponseEntity.ok(vehiculeService.affecterVehiculeAEquipement(idVehicule, idEquipement));
    }

    @PostMapping("/maintenance")
    @Operation(summary = "Créer une maintenance pour un véhicule",
            description = "Crée une maintenance datée d'aujourd'hui sans modifier le statut du véhicule.")
    @ApiResponse(responseCode = "201", description = "Maintenance créée",
            content = @Content(schema = @Schema(implementation = VehiculeDTO.class)))
    @ApiResponse(responseCode = "400", description = "Paramètre manquant ou invalide",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<VehiculeDTO> affecterMaintenance(@RequestParam String description,
                                                           @RequestParam String immatriculation) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vehiculeService.affecterMaintenanceAvehicule(description, immatriculation));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un véhicule", description = "Supprime le véhicule correspondant à l'identifiant fourni.")
    @ApiResponse(responseCode = "204", description = "Véhicule supprimé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vehiculeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
