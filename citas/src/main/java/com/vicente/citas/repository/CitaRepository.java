package com.vicente.citas.repository;

import com.vicente.citas.entity.Cita;
import com.vicente.commons.enums.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findAllByEstadoRegistro(EstadoRegistro estadoRegistro);
}
