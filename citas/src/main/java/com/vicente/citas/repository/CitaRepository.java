package com.vicente.citas.repository;

import com.vicente.citas.entity.Cita;
import com.vicente.citas.enums.EstadoCita;
import com.vicente.commons.enums.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Collection;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findAllByEstadoRegistro(EstadoRegistro estadoRegistro);

    boolean existsByIdPacienteAndEstadoCitaInAndEstadoRegistro(
            Long idPaciente, Collection<EstadoCita> estados, EstadoRegistro estadoRegistro);

    boolean existsByIdPacienteAndEstadoCitaInAndEstadoRegistroAndIdNot(
            Long idPaciente, Collection<EstadoCita> estados, EstadoRegistro estadoRegistro, Long idCita);

    boolean existsByIdMedicoAndEstadoCitaInAndEstadoRegistroAndIdNot(
            Long idMedico, Collection<EstadoCita> estados, EstadoRegistro estadoRegistro, Long idCita);

    boolean existsByIdMedicoAndEstadoCitaInAndEstadoRegistro(
            Long idMedico, Collection<EstadoCita> estados, EstadoRegistro estadoRegistro);


}
