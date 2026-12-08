package com.rodrigo.pacientes.repository;


import com.rodrigo.commons.enums.EstadoRegistro;
import com.rodrigo.pacientes.entity.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    List<Paciente> findByEstadoRegistro(EstadoRegistro estado);

    Optional<Paciente> findByIdAndEstadoRegistro(Long id, EstadoRegistro estado);

    boolean existsByEmailAndEstadoRegistro(String email, EstadoRegistro estado);

    boolean existsByTelefonoAndEstadoRegistro(String telefono, EstadoRegistro estado);

    boolean existsByEmailAndEstadoRegistroAndIdNot(String email, EstadoRegistro estado, Long id);

    boolean existsByTelefonoAndEstadoRegistroAndIdNot(String telefono, EstadoRegistro estado, Long id);
}
