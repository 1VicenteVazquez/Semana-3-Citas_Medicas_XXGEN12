package com.vicente.pacientes.controller;

import com.vicente.commons.controller.CrudController;
import com.vicente.commons.docs.ProblemaDoc;
import com.vicente.commons.dto.pacientes.PacienteRequest;
import com.vicente.commons.dto.pacientes.PacienteResponse;
import com.vicente.pacientes.service.PacienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pacientes/")
@Validated
@Tag(name = "API Pacientes", description = "Métodos para la gestión de pacientes")
public class PacienteController
        extends CrudController<PacienteRequest, PacienteResponse, PacienteService> {

    public PacienteController(PacienteService service) {
        super(service);
    }

    @GetMapping("/id-paciente/{id}")
    @Operation(summary = "Obtener paciente por id sin importar el estado del registro")
    @ApiResponse(responseCode = "200", description = "Paciente encontrado sin filtrar estado")
    @ApiResponse(responseCode = "404", description = "El paciente no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<PacienteResponse> obtenerPacientePorIdSinEstado(
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id) {
        return ResponseEntity.ok(service.obtenerPacientePorIdSinEstado(id));
    }
}
