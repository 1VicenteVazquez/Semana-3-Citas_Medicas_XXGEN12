package com.vicente.medicos.service;

import com.vicente.commons.dto.citas.CitasMedicoIntegridadResponse;
import com.vicente.commons.dto.medicos.MedicoRequest;
import com.vicente.commons.dto.medicos.MedicoResponse;
import com.vicente.commons.enums.DisponibilidadMedico;
import com.vicente.commons.enums.EspecialidadMedico;
import com.vicente.commons.enums.EstadoRegistro;
import com.vicente.commons.exceptions.ConflictoException;
import com.vicente.commons.exceptions.RecursoNoEncontradoException;
import com.vicente.medicos.client.CitasIntegridadClient;
import com.vicente.medicos.entity.Medico;
import com.vicente.medicos.mapper.MedicoMapper;
import com.vicente.medicos.repository.MedicoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MedicoServiceImpl implements MedicoService {

    private final MedicoRepository medicoRepository;

    private final MedicoMapper medicoMapper;
    private final CitasIntegridadClient citasIntegridadClient;


    @Override
    @Transactional(readOnly = true)
    public List<MedicoResponse> listar() {

        log.info("Listando todos los médicos activos");

        return medicoRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(medicoMapper::entidadAResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MedicoResponse obtenerPorId(Long id) {
        return medicoMapper.entidadAResponse(obtenerMedicoActivoPorId(id));
    }

    @Transactional(readOnly = true)
    public MedicoResponse obtenerMedicoPorIdSinEstado(Long id) {

        log.info("Buscando médico sin estado con id: {}", id);
        return medicoMapper.entidadAResponse(medicoRepository.findById(id).orElseThrow(
                () -> new RecursoNoEncontradoException("Médico sin estado no encontrado con id: " + id)
        ));
    }

    @Override
    public MedicoResponse registrar(MedicoRequest request) {

        log.info("Registrando nuevo médico: {}", request.nombre());

        validarDatosUnicos(request);

        Medico medico = medicoMapper.requestAEntidad(request);

        medico.actualizarEspecialidad(
                EspecialidadMedico.obtenerEspecialidadPorCodigo(
                        request.idEspecialidad()));

        medico = medicoRepository.saveAndFlush(medico);

        log.info("Médico registrado correctamente con id: {}", medico.getId());

        return medicoMapper.entidadAResponse(medico);
    }


    @Override
    public MedicoResponse actualizar(MedicoRequest request, Long id) {
        Medico medico = obtenerMedicoActivoPorId(id);
        validarSinCitasBloqueantes(id);

        validarCambiosUnicos(request, id);

        log.info("Actualizando médico activo con id: {}", id);

        medico.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.edad(),
                request.email(),
                request.telefono(),
                request.cedulaProfesional(),
                EspecialidadMedico.obtenerEspecialidadPorCodigo(request.idEspecialidad()));

        log.info("Médico con id: {} actualizado", id);
        return medicoMapper.entidadAResponse(medico);

    }

    @Override
    public void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad) {

        Medico medico = obtenerMedicoActivoPorId(idMedico);
        DisponibilidadMedico nuevaDisponibilidad = DisponibilidadMedico
                .obtenerDisponibilidadPorCodigo(idDisponibilidad);

        validarSinCitasActivas(idMedico);
        cambiarDisponibilidad(medico, nuevaDisponibilidad, idMedico);
    }

    @Override
    public void actualizarDisponibilidadDesdeCita(Long idMedico, Long idDisponibilidad) {
        Medico medico = obtenerMedicoActivoPorId(idMedico);
        DisponibilidadMedico nuevaDisponibilidad = DisponibilidadMedico
                .obtenerDisponibilidadPorCodigo(idDisponibilidad);

        cambiarDisponibilidad(medico, nuevaDisponibilidad, idMedico);
    }

    @Override
    public void eliminar(Long id) {

        Medico medico = obtenerMedicoActivoPorId(id);
        validarSinCitasBloqueantes(id);

        log.info("Eliminando el médico activo con id: {}", id);

        medico.eliminar();

        medicoRepository.saveAndFlush(medico);

        log.info("Médico activo con id: {} eliminado", id);
    }

    private Medico obtenerMedicoActivoPorId(Long id){

        log.info("Buscando médico activo con id: {}", id);
        return medicoRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO).orElseThrow(
                () -> new RecursoNoEncontradoException("Médico sin estado no encontrado con id: " + id));
    }

    private void validarDatosUnicos(MedicoRequest request){
        log.info("Validando email único...");
        if (medicoRepository.existsByEmailIgnoreCaseAndEstadoRegistro(
                request.email().trim(), EstadoRegistro.ACTIVO))
            throw new ConflictoException("Ya existe un médico activo registrado con el email " + request.email());


        log.info("Validando teléfono único...");
        if (medicoRepository.existsByTelefonoAndEstadoRegistro(
                request.telefono().trim(), EstadoRegistro.ACTIVO))
            throw new ConflictoException("Ya existe un médico activo registrado con el teléono " + request.telefono());


        log.info("Validando cédula profesional único...");
        if (medicoRepository.existsByCedulaProfesionalIgnoreCaseAndEstadoRegistro(
                request.cedulaProfesional().trim(), EstadoRegistro.ACTIVO))
            throw new ConflictoException("Ya existe un médico activo registrado con el cédula profesional " + request.cedulaProfesional());
    }


    private void validarCambiosUnicos(MedicoRequest request, Long id){
        log.info("Validando cambio en email único...");
        if (medicoRepository.existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
                request.email().trim(), EstadoRegistro.ACTIVO, id))
            throw new ConflictoException("Ya existe un médico activo registrado con el email " + request.email());


        log.info("Validando cambio en teléfono único...");
        if (medicoRepository.existsByTelefonoAndEstadoRegistroAndIdNot(
                request.telefono().trim(), EstadoRegistro.ACTIVO, id))
            throw new ConflictoException("Ya existe un médico activo registrado con el teléono " + request.telefono());


        log.info("Validando cambio en cédula profesional único...");
        if (medicoRepository.existsByCedulaProfesionalIgnoreCaseAndEstadoRegistroAndIdNot(
                request.cedulaProfesional().trim(), EstadoRegistro.ACTIVO, id))
            throw new ConflictoException("Ya existe un médico activo registrado con el cédula profesional " + request.cedulaProfesional());
    }


    private void validarSinCitasBloqueantes(Long idMedico) {
        CitasMedicoIntegridadResponse integridad =
                citasIntegridadClient.consultarIntegridadDeMedico(idMedico);

        if (integridad.tieneCitasBloqueantes()) {
            throw new ConflictoException(
                    "El médico tiene citas confirmadas o en curso y no puede actualizarse ni eliminarse");
        }
    }

    private void validarSinCitasActivas(Long idMedico) {
        CitasMedicoIntegridadResponse integridad =
                citasIntegridadClient.consultarIntegridadDeMedico(idMedico);

        if (integridad.tieneCitasActivas()) {
            throw new ConflictoException(
                    "El médico tiene citas activas y no se puede cambiar manualmente su disponibilidad");
        }
    }

    private void cambiarDisponibilidad(
            Medico medico, DisponibilidadMedico nuevaDisponibilidad, Long idMedico) {
        log.info("Actualizando disponibilidad del médico activo con id: {}", idMedico);

        DisponibilidadMedico disponibilidadAnterior = medico.getDisponibilidad();
        medico.actualizarDisponibilidad(nuevaDisponibilidad);

        log.info("Disponibilidad del médico activo con id {} cambió de {} a {}",
                idMedico, disponibilidadAnterior, nuevaDisponibilidad);
    }

}
