package tn.esprit.autoloc.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.dto.response.ContratDTO;
import tn.esprit.autoloc.exception.ErrorResponse;
import tn.esprit.autoloc.service.IContratService;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/contrats")
@RequiredArgsConstructor
@Tag(name = "Contrats", description = "Affectation des contrats aux réservations")
public class ContratController {

    private final IContratService contratService;

    @PostMapping("/affecter")
    @Operation(summary = "Affecter un contrat à une réservation",
            description = "Recherche une réservation par dates, calcule son montant et la confirme.")
    @ApiResponse(responseCode = "201", description = "Contrat créé",
            content = @Content(schema = @Schema(implementation = ContratDTO.class)))
    @ApiResponse(responseCode = "400", description = "La date de fin doit être après la date de début",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Réservation introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Réservation ambiguë ou déjà associée à un contrat",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<ContratDTO> affecter(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                                LocalDate dateSignature,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                                LocalDate dateDebut,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                                LocalDate dateFin) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin));
    }
}
