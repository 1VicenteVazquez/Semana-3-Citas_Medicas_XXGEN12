package com.vicente.medicos.service;

import com.vicente.commons.dto.medicos.MedicoRequest;
import com.vicente.commons.dto.medicos.MedicoResponse;
import com.vicente.commons.service.CrudService;

public interface MedicoService extends CrudService<MedicoRequest, MedicoResponse> {
    MedicoResponse obtenerMedicoPorIdSinEstado(Long id);

    void actualizarDisponibilidadMedico(Long idMedico, Long idDespinibilidad);

    void actualizarDisponibilidadDesdeCita(Long idMedico, Long idDisponibilidad);

}
