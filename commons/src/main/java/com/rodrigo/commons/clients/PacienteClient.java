package com.rodrigo.commons.clients;

import com.rodrigo.commons.dto.pacientes.PacientesResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "pacientes")
public interface PacienteClient {

    @GetMapping("/{id}")
    PacientesResponse obtenerPacienteActivoPorId(@PathVariable Long id);

    @GetMapping("/id-paciente/{id}")
    PacientesResponse obtenerPacienteSinEstadoPorId(@PathVariable Long id);
}
