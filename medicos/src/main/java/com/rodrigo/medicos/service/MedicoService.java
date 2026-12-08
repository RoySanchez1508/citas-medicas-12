package com.rodrigo.medicos.service;

import com.rodrigo.commons.dto.medicos.MedicoRequest;
import com.rodrigo.commons.dto.medicos.MedicoResponse;
import com.rodrigo.commons.service.CrudService;

public interface MedicoService extends CrudService<MedicoRequest, MedicoResponse> {

    MedicoResponse obtenerMedicoPorIdSinEstado(Long id);

    void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad);
}
