package com.vicente.medicos.controller;

import com.vicente.commons.controller.CrudController;
import com.vicente.commons.docs.ProblemaDoc;
import com.vicente.commons.dto.medicos.MedicoRequest;
import com.vicente.commons.dto.medicos.MedicoResponse;
import com.vicente.medicos.service.MedicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "API Médicos", description = "Métodos para la gestión de médicos")
public class MedicoController extends CrudController<MedicoRequest, MedicoResponse, MedicoService> {

    public MedicoController(MedicoService service) {
        super(service);
    }

    @GetMapping("/id-medico/{id}")
    @Operation(summary = "Obtener médico por id sin importar el estado del registro")
    @ApiResponse(responseCode = "200", description = "Médico sin estado encontrado")
    @ApiResponse(responseCode = "404", description = "El médico sin estado no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<MedicoResponse> obtenerMedicoPorIdSinEstado(
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id
    ) {
        return ResponseEntity.ok(service.obtenerMedicoPorIdSinEstado(id));
    }

    @PutMapping("/{idMedico}/disponibilidad/{idDisponibilidad}")
    @Operation(summary = "Actualizar manualmente la disponibilidad del médico",
            description = "Solo se permite cuando el médico no tiene citas activas.")
    @ApiResponse(responseCode = "204", description = "Disponibilidad del médico actualizada")
    @ApiResponse(responseCode = "409", description = "La disponibilidad del médico no puede " +
            "actualizarse por regla de negocio",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<Void> actualizarDisponibilidadMedico(
            @PathVariable @Positive(message = "El idMedico debe ser positivo") Long idMedico,
            @PathVariable @Positive(message = "El idDisponibilidad debe ser positivo") Long idDisponibilidad
    ) {
        service.actualizarDisponibilidadMedico(idMedico, idDisponibilidad);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Sincronizar disponibilidad desde Citas",
            description = "Uso interno para reflejar el estado actual de una cita.")
    @ApiResponse(responseCode = "204", description = "Disponibilidad sincronizada")
    @ApiResponse(responseCode = "404", description = "Médico activo no encontrado",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @PutMapping("/integridad/citas/medicos/{idMedico}/disponibilidad/{idDisponibilidad}")
    public ResponseEntity<Void> actualizarDisponibilidadDesdeCita(
            @PathVariable @Positive Long idMedico,
            @PathVariable @Positive Long idDisponibilidad) {

        service.actualizarDisponibilidadDesdeCita(idMedico, idDisponibilidad);
        return ResponseEntity.noContent().build();
    }

}
