package com.rodrigo.pacientes.service;


import com.rodrigo.commons.dto.pacientes.PacientesRequest;
import com.rodrigo.commons.dto.pacientes.PacientesResponse;
import com.rodrigo.commons.service.CrudService;

public interface PacienteService extends CrudService<PacientesRequest, PacientesResponse> {

    /** Permite consultar pacientes ELIMINADO que no aparecen en el listado normal */
    PacientesResponse obtenerSinValidarEstado(Long id);
}
