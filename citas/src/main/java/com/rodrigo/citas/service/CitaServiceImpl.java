package com.rodrigo.citas.service;

import com.rodrigo.citas.dto.CitaRequest;
import com.rodrigo.citas.dto.CitaResponse;
import com.rodrigo.citas.entity.Cita;
import com.rodrigo.citas.enums.EstadoCita;
import com.rodrigo.citas.mapper.CitaMapper;
import com.rodrigo.citas.repositories.CitaRepository;
import com.rodrigo.commons.enums.EstadoRegistro;
import com.rodrigo.commons.exceptions.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CitaServiceImpl implements CitaService{

    private final CitaRepository citaRepository;
    private final CitaMapper citaMapper;


    @Override
    @Transactional(readOnly = true)
    public List<CitaResponse> listar() {
        log.info("Listando todas las citas activas");

        return citaRepository.findAllByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(cita -> citaMapper.entidadAResponse(
                        cita,
                        null,
                        null
                )).toList();
    }

    @Override
    public CitaResponse obtenerPorId(Long id) {
        return citaMapper.entidadAResponse(obtenerCitaOException(id));
    }

    @Override
    public CitaResponse registrar(CitaRequest request) {
        log.info("Registrando una nueva cita...");

        Cita cita = citaMapper.requestAEntidad(request);

        log.info("Cita registrada");

        return citaMapper.entidadAResponse(cita, null, null);
    }

    @Override
    public CitaResponse actualizar(CitaRequest request, Long id) {
        Cita cita = obtenerCitaOException(id);

        log.info("Actualizando cita con id {}", id);

        cita.actualizar(
                request.idPaciente(),
                request.idMedico(),
                request.fechaCita(),
                request.sintomas());

        log.info("Cita con id {} actualizada", id);

        return citaMapper.entidadAResponse(cita, null, null);
    }

    @Override
    public void actualizarEstadoCita(Long idCita, Long idEstadoCita) {

        Cita cita = obtenerCitaOException(idCita);

        log.info("Actualizando estado de la cita con id {}", idCita);

        cita.actualizarEstadoCita(
                EstadoCita.obtenerEstadoCitaPorCodigo(idEstadoCita));

        citaRepository.saveAndFlush(cita);

        log.info("Estado de la cita con id {} actualizado", idCita);
    }

    @Override
    public void eliminar(Long id) {

        Cita cita = obtenerCitaOException(id);

        log.info("Eliminando cita con id: {}", id);

        cita.eliminar();

        citaRepository.saveAndFlush(cita);

        log.info("Cita con id {} ha sido marcado como eliminada", id);
    }

    private Cita obtenerCitaOException(Long id){

        log.info("Buscando cita con id: {}", id);
        return citaRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException(
                        "Cita no encontrada con id: "+ id));
    }
}
