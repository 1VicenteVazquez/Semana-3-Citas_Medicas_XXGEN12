package com.vicente.citas.service;

import com.vicente.citas.dto.CitaRequest;
import com.vicente.citas.dto.CitaResponse;
import com.vicente.commons.dto.citas.CitasBloqueantesResponse;
import com.vicente.commons.dto.citas.CitasMedicoIntegridadResponse;
import com.vicente.commons.service.CrudService;

public interface CitaService extends CrudService<CitaRequest, CitaResponse> {

    void actualizarEstadoCita(Long idCita, Long idEstadoCita);

    CitasBloqueantesResponse consultarCitasBloqueantesDePaciente(Long idPaciente);

    CitasMedicoIntegridadResponse consultarIntegridadDeMedico(Long idMedico);

}
