package com.rodrigo.citas.service;

import com.rodrigo.citas.dto.CitaRequest;
import com.rodrigo.citas.dto.CitaResponse;
import com.rodrigo.commons.service.CrudService;

public interface CitaService extends CrudService<CitaRequest, CitaResponse> {

    void actualizarEstadoCita (Long idCita, Long idEstadoCita);

    boolean pacienteTieneCitaConfirmadaoEnCurso(Long idPaciente);
}
