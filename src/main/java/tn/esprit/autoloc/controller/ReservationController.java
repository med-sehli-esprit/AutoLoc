package tn.esprit.autoloc.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.dto.request.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.dto.response.ReservationResponseDTO;
import tn.esprit.autoloc.exception.ErrorResponse;
import tn.esprit.autoloc.service.IReservationService;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "Réservations", description = "Affectation des clients et création groupée de réservations avec contrat")
public class ReservationController {

    private final IReservationService reservationService;

    @PutMapping("/{idReservation}/client")
    @Operation(summary = "Affecter une réservation à un client",
            description = "Recherche le client par nom et prénom, puis l'associe à la réservation.")
    @ApiResponse(responseCode = "200", description = "Client affecté",
            content = @Content(schema = @Schema(implementation = ReservationResponseDTO.class)))
    @ApiResponse(responseCode = "400", description = "Identifiant ou paramètre invalide",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Client ou réservation introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Plusieurs clients correspondent aux critères",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<ReservationResponseDTO> affecterClient(@PathVariable Long idReservation,
                                                                  @RequestParam String nom,
                                                                  @RequestParam String prenom) {
        return ResponseEntity.ok(reservationService.affecterReservationAClient(idReservation, nom, prenom));
    }

    @PostMapping("/avec-contrat")
    @Operation(summary = "Créer une réservation avec son contrat",
            description = "Crée dans une transaction une réservation confirmée et le contrat associé.")
    @ApiResponse(responseCode = "201", description = "Réservation et contrat créés",
            content = @Content(schema = @Schema(implementation = ReservationResponseDTO.class)))
    @ApiResponse(responseCode = "400", description = "Dates incohérentes ou corps invalide",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Client ou véhicule introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Conflit lors de l'enregistrement",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<ReservationResponseDTO> creerAvecContrat(
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.creerReservationEtContratAssocie(requestDTO));
    }
}
