package com.vicente.pacientes.service;

import com.vicente.commons.dto.pacientes.PacienteRequest;
import com.vicente.commons.dto.pacientes.PacienteResponse;
import com.vicente.commons.service.CrudService;

public interface PacienteService extends CrudService<PacienteRequest, PacienteResponse> {

    PacienteResponse obtenerPacientePorIdSinEstado(Long id);
}
