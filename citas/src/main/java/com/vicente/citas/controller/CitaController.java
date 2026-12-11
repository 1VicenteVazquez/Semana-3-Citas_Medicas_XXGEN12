package com.vicente.citas.controller;

import com.vicente.citas.dto.CitaRequest;
import com.vicente.citas.dto.CitaResponse;
import com.vicente.citas.service.CitaService;
import com.vicente.commons.controller.CrudController;
import com.vicente.commons.docs.ProblemaDoc;
import com.vicente.commons.dto.citas.CitasBloqueantesResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import com.vicente.commons.dto.citas.CitasMedicoIntegridadResponse;

@RestController
@Tag(name = "API Citas", description = "Métodos para la gestión de citas")
public class CitaController extends CrudController<CitaRequest, CitaResponse, CitaService> {

    public CitaController(CitaService service) {
        super(service);
    }



    @Operation(
            summary = "Actualizar estado de la cita",
            description = "Actualiza el estado de una cita utilizando " +
                    "el identificador de la cita y el identificador del nuevo estado."
    )

    @ApiResponse(responseCode = "204", description = "Estado de la cita actualizado")
    @ApiResponse(responseCode = "409", description = "El estado de la cita no puede " +
            "actualizarse por regla de negocio",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @PatchMapping("/{idCita}/estado/{idEstado}")
    public ResponseEntity<Void> actualizarEstadoCita(
            @PathVariable @Positive(message = "El idCita debe ser positivo") Long idCita,
            @PathVariable @Positive(message = "El idEstado debe ser positivo") Long idEstado) {

        service.actualizarEstadoCita(idCita, idEstado);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Consultar si un paciente tiene citas que bloquean cambios",
            description = "Uso interno de Pacientes. Solo CONFIRMADA o EN_CURSO bloquean actualizar o dar de baja al paciente."
    )
    @ApiResponse(responseCode = "200", description = "Resultado de la consulta")
    @GetMapping("/integridad/pacientes/{idPaciente}/citas-bloqueantes")
    public ResponseEntity<CitasBloqueantesResponse> consultarCitasBloqueantesDePaciente(
            @PathVariable @Positive(message = "El idPaciente debe ser positivo") Long idPaciente) {
        return ResponseEntity.ok(service.consultarCitasBloqueantesDePaciente(idPaciente));
    }

    @Operation(
            summary = "Consultar la integridad de las citas de un médico",
            description = "Uso interno de Médicos para validar cambios y disponibilidad."
    )
    @ApiResponse(responseCode = "200", description = "Resumen de citas del médico")
    @GetMapping("/integridad/medicos/{idMedico}/citas")
    public ResponseEntity<CitasMedicoIntegridadResponse> consultarIntegridadDeMedico(
            @PathVariable @Positive(message = "El idMedico debe ser positivo") Long idMedico) {
        return ResponseEntity.ok(service.consultarIntegridadDeMedico(idMedico));
    }

}
