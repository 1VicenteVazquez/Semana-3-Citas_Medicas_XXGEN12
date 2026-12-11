package com.vicente.citas.service;

import com.vicente.citas.dto.CitaRequest;
import com.vicente.citas.dto.CitaResponse;
import com.vicente.citas.entity.Cita;
import com.vicente.citas.enums.EstadoCita;
import com.vicente.citas.mapper.CitaMapper;
import com.vicente.citas.repository.CitaRepository;
import com.vicente.commons.clients.MedicoClient;
import com.vicente.commons.clients.PacienteClient;
import com.vicente.commons.dto.citas.CitasBloqueantesResponse;
import com.vicente.commons.dto.citas.CitasMedicoIntegridadResponse;
import com.vicente.commons.dto.medicos.MedicoResponse;
import com.vicente.commons.dto.pacientes.PacienteResponse;
import com.vicente.commons.enums.DisponibilidadMedico;
import com.vicente.commons.enums.EstadoRegistro;
import com.vicente.commons.exceptions.ConflictoException;
import com.vicente.commons.exceptions.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class CitaServiceImpl implements CitaService {

    private static final List<EstadoCita> ESTADOS_CITA_ACTIVA_PACIENTE =
            List.of(EstadoCita.PENDIENTE, EstadoCita.CONFIRMADA, EstadoCita.EN_CURSO);

    private static final List<EstadoCita> ESTADOS_CITA_BLOQUEANTE =
            List.of(EstadoCita.CONFIRMADA, EstadoCita.EN_CURSO);

    private static final List<EstadoCita> ESTADOS_CITA_ACTIVA_MEDICO =
            List.of(EstadoCita.PENDIENTE, EstadoCita.CONFIRMADA, EstadoCita.EN_CURSO);

    private final CitaRepository citaRepository;
    private final CitaMapper citaMapper;
    private final MedicoClient medicoClient;
    private final PacienteClient pacienteClient;

    @Override
    @Transactional(readOnly = true)
    public List<CitaResponse> listar() {
        log.info("Listando todas las citas activas");

        return citaRepository.findAllByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(cita -> citaMapper.entidadAResponse(
                        cita,
                        obtenerPacienteSinEstado(cita.getIdPaciente()),
                        obtenerMedicoSinEstadp(cita.getIdMedico())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CitaResponse obtenerPorId(Long id) {

        Cita cita = obtenerCitaOException(id);

        return citaMapper.entidadAResponse(
                cita,
                obtenerPacienteSinEstado(cita.getIdPaciente()),
                medicoClient.obtenerMedicoSinEstadoPorId(cita.getIdMedico())
        );
    }

    @Override
    @Transactional
    public CitaResponse registrar(CitaRequest request) {

        log.info("Registrando nueva cita...");

        PacienteResponse paciente = obtenerPacienteActivo(request.idPaciente());
        validarPacienteSinCitaActiva(request.idPaciente(), null);
        MedicoResponse medico = obtenerMedicoActivo(request.idMedico());

        validarMedicoActivoDisponible(medico);

        Cita cita = citaMapper.requestAEntidad(request);

        citaRepository.saveAndFlush(cita);

        log.info("Cita registrada");

        cambiaDiponibilidadMedicoSegunEstadoCita(
                medico.id(), cita.getEstadoCita(), cita.getId());

        return citaMapper.entidadAResponse(cita, paciente, medico);
    }

    @Override
    @Transactional
    public CitaResponse actualizar(CitaRequest request, Long id) {
        Cita cita = obtenerCitaOException(id);

        if (!cita.getEstadoCita().isActualizable())
            throw new ConflictoException("La cita con estado " + cita.getEstadoCita() + " no puede actualizarse");

        PacienteResponse paciente = obtenerPacienteActivo(request.idPaciente());
        validarPacienteSinCitaActiva(request.idPaciente(), cita.getId());
        Long idMedicoAnterior = cita.getIdMedico();
        MedicoResponse medico = obtenerMedicoActivo(request.idMedico());

        boolean cambioMedico = !Objects.equals(idMedicoAnterior, medico.id());
        if (cambioMedico) {
            validarMedicoActivoDisponible(medico);
        }

        log.info("Actualizando cita con id: {}", id);

        cita.actualizar(
                request.idPaciente(),
                request.idMedico(),
                request.fechaCita(),
                request.sintomas()
        );

        citaRepository.saveAndFlush(cita);

        if (cambioMedico) {
            if (!existeOtraCitaActivaDelMedico(idMedicoAnterior, cita.getId())) {
                actualizarDisponibilidadMedico(
                        idMedicoAnterior, DisponibilidadMedico.DISPONIBLE.getCodigo());
            }
            cambiaDiponibilidadMedicoSegunEstadoCita(
                    medico.id(), cita.getEstadoCita(), cita.getId());
        }

        log.info("Cita con id {} actualizada", id);

        return citaMapper.entidadAResponse(cita, paciente, medico);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Cita cita = obtenerCitaOException(id);

        log.info("Eliminando cita con id: {}", id);

        cita.eliminar();

        citaRepository.saveAndFlush(cita);

        log.info("Cita con id {} ha sido eliminada", id);

        if (cita.getEstadoCita() == EstadoCita.PENDIENTE
                && !existeOtraCitaActivaDelMedico(cita.getIdMedico(), cita.getId()))
            actualizarDisponibilidadMedico(
                    cita.getIdMedico(),
                    DisponibilidadMedico.DISPONIBLE.getCodigo());
    }

    @Override
    @Transactional
    public void actualizarEstadoCita(Long idCita, Long idEstadoCita) {

        Cita cita = obtenerCitaOException(idCita);

        log.info("Actualizando estado de la cita con id: {}", idCita);

        cita.actualizarEstadoCita(
                EstadoCita.obtenerEstadoCitaPorCodigo(idEstadoCita)
        );

        citaRepository.saveAndFlush(cita);

        log.info("Estado de la cita con id {} acualizada", idCita);

        cambiaDiponibilidadMedicoSegunEstadoCita(
                cita.getIdMedico(), cita.getEstadoCita(), cita.getId()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public CitasBloqueantesResponse consultarCitasBloqueantesDePaciente(Long idPaciente) {
        boolean bloqueado = citaRepository.existsByIdPacienteAndEstadoCitaInAndEstadoRegistro(
                idPaciente,
                ESTADOS_CITA_BLOQUEANTE,
                EstadoRegistro.ACTIVO);
        return new CitasBloqueantesResponse(bloqueado);
    }

    @Override
    @Transactional(readOnly = true)
    public CitasMedicoIntegridadResponse consultarIntegridadDeMedico(Long idMedico) {
        boolean tieneCitasActivas =
                citaRepository.existsByIdMedicoAndEstadoCitaInAndEstadoRegistro(
                        idMedico,
                        ESTADOS_CITA_ACTIVA_MEDICO,
                        EstadoRegistro.ACTIVO);

        boolean tieneCitasBloqueantes =
                citaRepository.existsByIdMedicoAndEstadoCitaInAndEstadoRegistro(
                        idMedico,
                        ESTADOS_CITA_BLOQUEANTE,
                        EstadoRegistro.ACTIVO);

        return new CitasMedicoIntegridadResponse(
                tieneCitasActivas,
                tieneCitasBloqueantes);
    }


    private Cita obtenerCitaOException(Long id) {
        log.info("Buscando cita con id: {}", id);

        return citaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Cita no encontrada con id: " + id));
    }



    private MedicoResponse obtenerMedicoActivo(Long id){
        log.info("Buscando medicos activos con id {} en el serivicio remosto...", id);

        return medicoClient.obtenerMedicoActivoPorId(id);
    }

    private PacienteResponse obtenerPacienteActivo(Long id) {
        log.info("Buscando paciente activo con id {} en el servicio remoto...", id);
        return pacienteClient.obtenerPacienteActivoPorId(id);
    }

    private PacienteResponse obtenerPacienteSinEstado(Long id) {
        log.info("Buscando paciente sin filtrar estado con id {} en el servicio remoto...", id);
        return pacienteClient.obtenerPacienteSinEstadoPorId(id);
    }

    private void validarPacienteSinCitaActiva(Long idPaciente, Long idCitaActual) {
        boolean tieneCitaActiva = idCitaActual == null
                ? citaRepository.existsByIdPacienteAndEstadoCitaInAndEstadoRegistro(
                        idPaciente, ESTADOS_CITA_ACTIVA_PACIENTE, EstadoRegistro.ACTIVO)
                : citaRepository.existsByIdPacienteAndEstadoCitaInAndEstadoRegistroAndIdNot(
                        idPaciente, ESTADOS_CITA_ACTIVA_PACIENTE, EstadoRegistro.ACTIVO, idCitaActual);

        if (tieneCitaActiva) {
            throw new ConflictoException("El paciente ya tiene una cita activa");
        }
    }

    private boolean existeOtraCitaActivaDelMedico(Long idMedico, Long idCitaActual) {
        return citaRepository.existsByIdMedicoAndEstadoCitaInAndEstadoRegistroAndIdNot(
                idMedico, ESTADOS_CITA_ACTIVA_MEDICO, EstadoRegistro.ACTIVO, idCitaActual);
    }

    private MedicoResponse obtenerMedicoSinEstadp(Long id){
        log.info("Buscando medicos sin estado con id {} en el serivicio remosto...", id);

        return medicoClient.obtenerMedicoSinEstadoPorId(id);
    }

    private void validarMedicoActivoDisponible(MedicoResponse medico){
        log.info("validando si el medico activo esta disponible ...");

        if (!DisponibilidadMedico.DISPONIBLE.getCodigo().equals(medico.idDisponibilidad()))

            throw new ConflictoException("El medico activo no esta disponible para consulta");
    }
    
    private void actualizarDisponibilidadMedico(Long idMedico, Long idDisponobilidad){
        log.info("Actualizando disponibilidad del medico en el servicio remosto ....");

        medicoClient.actualizarDisponibilidadMedico(idMedico, idDisponobilidad);

        log.info("Disponibilidad del medico actualizada en el servicio remoto ");
    }


    private void cambiaDiponibilidadMedicoSegunEstadoCita(
            long idMedico, EstadoCita estadoCita, Long idCitaActual) {
        switch (estadoCita ){
            case PENDIENTE, CONFIRMADA ->
                    actualizarDisponibilidadMedico(idMedico, DisponibilidadMedico.NO_DISPONIBLE.getCodigo());

            case FINALIZADA, CANCELADA -> {
                if (!existeOtraCitaActivaDelMedico(idMedico, idCitaActual)) {
                    actualizarDisponibilidadMedico(
                            idMedico, DisponibilidadMedico.DISPONIBLE.getCodigo());
                }
            }

            case EN_CURSO ->
                    actualizarDisponibilidadMedico(idMedico, DisponibilidadMedico.EN_CONSULTA.getCodigo());

        }
    }

}
