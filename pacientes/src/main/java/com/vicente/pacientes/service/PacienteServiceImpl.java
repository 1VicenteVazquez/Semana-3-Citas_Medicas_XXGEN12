package com.vicente.pacientes.service;

import com.vicente.commons.dto.pacientes.PacienteRequest;
import com.vicente.commons.dto.pacientes.PacienteResponse;
import com.vicente.commons.enums.EstadoRegistro;
import com.vicente.commons.exceptions.ConflictoException;
import com.vicente.commons.exceptions.RecursoNoEncontradoException;
import com.vicente.pacientes.client.CitasClient;
import com.vicente.pacientes.entity.Paciente;
import com.vicente.pacientes.mapper.PacienteMapper;
import com.vicente.pacientes.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PacienteServiceImpl implements PacienteService {

    private final PacienteRepository pacienteRepository;
    private final PacienteMapper pacienteMapper;
    private final CitasClient citasClient;

    @Override
    @Transactional(readOnly = true)
    public List<PacienteResponse> listar() {
        log.info("Listando pacientes activos");
        return pacienteRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(pacienteMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PacienteResponse obtenerPorId(Long id) {
        return pacienteMapper.entidadAResponse(obtenerPacienteActivoPorId(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PacienteResponse obtenerPacientePorIdSinEstado(Long id) {
        log.info("Buscando paciente sin filtrar estado con id: {}", id);
        Paciente paciente = pacienteRepository.findById(id).orElseThrow(
                () -> new RecursoNoEncontradoException("Paciente no encontrado con id: " + id));
        return pacienteMapper.entidadAResponse(paciente);
    }

    @Override
    public PacienteResponse registrar(PacienteRequest request) {
        log.info("Registrando paciente: {}", request.nombre());
        validarDatosUnicos(request, null);

        Paciente paciente = pacienteMapper.requestAEntidad(request);
        paciente = pacienteRepository.saveAndFlush(paciente);

        log.info("Paciente registrado correctamente con id: {}", paciente.getId());
        return pacienteMapper.entidadAResponse(paciente);
    }

    @Override
    public PacienteResponse actualizar(PacienteRequest request, Long id) {
        Paciente paciente = obtenerPacienteActivoPorId(id);
        validarSinCitasBloqueantes(id);
        validarDatosUnicos(request, id);

        log.info("Actualizando paciente activo con id: {}", id);
        paciente.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.edad(),
                request.peso(),
                request.estatura(),
                request.email(),
                request.telefono(),
                request.direccion());

        log.info("Paciente con id: {} actualizado", id);
        return pacienteMapper.entidadAResponse(paciente);
    }

    @Override
    public void eliminar(Long id) {
        Paciente paciente = obtenerPacienteActivoPorId(id);
        validarSinCitasBloqueantes(id);
        log.info("Eliminando lógicamente el paciente activo con id: {}", id);
        paciente.eliminarLogicamente();
        log.info("Paciente con id: {} eliminado lógicamente", id);
    }

    private Paciente obtenerPacienteActivoPorId(Long id) {
        return pacienteRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Paciente activo no encontrado con id: " + id));
    }

    private void validarSinCitasBloqueantes(Long idPaciente) {
        if (citasClient.consultarCitasBloqueantes(idPaciente).bloqueado()) {
            throw new ConflictoException(
                    "El paciente tiene citas confirmadas o en curso y no puede actualizarse ni eliminarse");
        }
    }

    private void validarDatosUnicos(PacienteRequest request, Long idActual) {
        String email = request.email().trim();
        String telefono = request.telefono().trim();
        boolean emailDuplicado = idActual == null
                ? pacienteRepository.existsByEmailIgnoreCaseAndEstadoRegistro(email, EstadoRegistro.ACTIVO)
                : pacienteRepository.existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
                        email, EstadoRegistro.ACTIVO, idActual);
        if (emailDuplicado) {
            throw new ConflictoException("Ya existe un paciente activo registrado con el email " + email);
        }

        boolean telefonoDuplicado = idActual == null
                ? pacienteRepository.existsByTelefonoAndEstadoRegistro(telefono, EstadoRegistro.ACTIVO)
                : pacienteRepository.existsByTelefonoAndEstadoRegistroAndIdNot(
                        telefono, EstadoRegistro.ACTIVO, idActual);
        if (telefonoDuplicado) {
            throw new ConflictoException("Ya existe un paciente activo registrado con el teléfono " + telefono);
        }
    }
}
