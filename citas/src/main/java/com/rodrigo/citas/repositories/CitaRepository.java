package com.rodrigo.citas.repositories;

import com.rodrigo.citas.entity.Cita;
import com.rodrigo.citas.enums.EstadoCita;
import com.rodrigo.commons.enums.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findAllByEstadoRegistro(EstadoRegistro estadoRegistro);

    boolean existsByIdPacienteAndEstadoCitaInAndEstadoRegistro(
            Long idPaciente,
            Collection<EstadoCita> estadosCita,
            EstadoRegistro estadoRegistro);
}
