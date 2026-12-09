package com.rodrigo.citas.service;

import com.rodrigo.citas.dto.CitaRequest;
import com.rodrigo.citas.dto.CitaResponse;
import com.rodrigo.citas.entity.Cita;
import com.rodrigo.citas.enums.EstadoCita;
import com.rodrigo.citas.mapper.CitaMapper;
import com.rodrigo.citas.repositories.CitaRepository;
import com.rodrigo.commons.clients.MedicoClient;
import com.rodrigo.commons.clients.PacienteClient;
import com.rodrigo.commons.dto.medicos.MedicoResponse;
import com.rodrigo.commons.dto.pacientes.PacientesResponse;
import com.rodrigo.commons.enums.DisponibilidadMedico;
import com.rodrigo.commons.enums.EstadoRegistro;
import com.rodrigo.commons.exceptions.ConflictoException;
import com.rodrigo.commons.exceptions.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CitaServiceImpl implements CitaService{

    // Estados que representan una cita "viva": bloquean otra cita para el mismo paciente
    private static final Set<EstadoCita> ESTADOS_ACTIVOS =
            EnumSet.of(EstadoCita.PENDIENTE, EstadoCita.CONFIRMADA, EstadoCita.EN_CURSO);

    private final CitaRepository citaRepository;
    private final CitaMapper citaMapper;

    private final MedicoClient medicoClient;

    private final PacienteClient pacienteClient;


    @Override
    @Transactional(readOnly = true)
    public List<CitaResponse> listar() {
        log.info("Listando todas las citas activas");

        return citaRepository.findAllByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(cita -> citaMapper.entidadAResponse(
                        cita,
                        obtenerPacienteSinEstado(cita.getIdPaciente()),
                        obtenerMedicoSinEstado(cita.getIdMedico())
                )).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CitaResponse obtenerPorId(Long id) {

        Cita cita = obtenerCitaOException(id);

        return citaMapper.entidadAResponse(
                cita,
                obtenerPacienteSinEstado(cita.getIdPaciente()),
                obtenerMedicoSinEstado(cita.getIdMedico()));
    }

    @Override
    public CitaResponse registrar(CitaRequest request) {
        log.info("Registrando una nueva cita...");

        PacientesResponse paciente = obtenerPacienteActivo(request.idPaciente());

        validarPacienteSinCitaActiva(request.idPaciente());

        MedicoResponse medico = obtenerMedicoActivo(request.idMedico());

        validarMedicoActivoDisponible(medico);

        Cita cita = citaMapper.requestAEntidad(request);

        citaRepository.saveAndFlush(cita);

        log.info("Cita registrada");

        cambiarDisponibilidadMedicoSegunEstadoCita(medico.id(), cita.getEstadoCita());

        return citaMapper.entidadAResponse(cita, paciente, medico);
    }

    @Override
    public CitaResponse actualizar(CitaRequest request, Long id) {
        Cita cita = obtenerCitaOException(id);

        if (cita.getEstadoCita() == EstadoCita.EN_CURSO)
            throw new ConflictoException("La cita esta en curso y no puede actualizarse");

        PacientesResponse paciente = obtenerPacienteActivo(request.idPaciente());

        boolean cambiaDePaciente = !Objects.equals(cita.getIdPaciente(), request.idPaciente());

        if (cambiaDePaciente)
            validarPacienteSinCitaActiva(request.idPaciente());

        MedicoResponse medico = obtenerMedicoActivo(request.idMedico());

        boolean cambiaDeMedico = !Objects.equals(cita.getIdMedico(), request.idMedico());

        if (cambiaDeMedico)
            validarMedicoActivoDisponible(medico);

        Long idMedicoAnterior = cita.getIdMedico();

        log.info("Actualizando cita con id {}", id);

        cita.actualizar(
                request.idPaciente(),
                request.idMedico(),
                request.fechaCita(),
                request.sintomas());

        citaRepository.saveAndFlush(cita);

        log.info("Cita con id {} actualizada", id);

        if (cambiaDeMedico) {
            actualizarDisponibilidadMedico(
                    idMedicoAnterior,
                    DisponibilidadMedico.DISPONIBLE.getCodigo());

            cambiarDisponibilidadMedicoSegunEstadoCita(
                    request.idMedico(),
                    cita.getEstadoCita());
        }

        return citaMapper.entidadAResponse(cita, paciente, medico);
    }

    @Override
    public void actualizarEstadoCita(Long idCita, Long idEstadoCita) {

        Cita cita = obtenerCitaOException(idCita);

        log.info("Actualizando estado de la cita con id {}", idCita);

        cita.actualizarEstadoCita(
                EstadoCita.obtenerEstadoCitaPorCodigo(idEstadoCita));

        citaRepository.saveAndFlush(cita);

        log.info("Estado de la cita con id {} actualizado", idCita);

        cambiarDisponibilidadMedicoSegunEstadoCita(cita.getIdMedico(), cita.getEstadoCita());
    }

    @Override
    public void eliminar(Long id) {

        Cita cita = obtenerCitaOException(id);

        log.info("Eliminando cita con id: {}", id);

        cita.eliminar();

        citaRepository.saveAndFlush(cita);

        log.info("Cita con id {} ha sido marcado como eliminada", id);

        if (cita.getEstadoCita()==EstadoCita.PENDIENTE)
            actualizarDisponibilidadMedico(
                    cita.getIdMedico(),
                    DisponibilidadMedico.DISPONIBLE.getCodigo());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean pacienteTieneCitaConfirmadaoEnCurso(Long idPaciente) {
        log.info("Verificando si el paciente {} tiene citas CONFIRMADA o EN_CURSO activas", idPaciente);

        return citaRepository.existsByIdPacienteAndEstadoCitaInAndEstadoRegistro(
                idPaciente,
                EnumSet.of(EstadoCita.CONFIRMADA, EstadoCita.EN_CURSO),
                EstadoRegistro.ACTIVO);
    }

    private Cita obtenerCitaOException(Long id){

        log.info("Buscando cita con id: {}", id);
        return citaRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException(
                        "Cita no encontrada con id: "+ id));
    }

    private void validarPacienteSinCitaActiva(Long idPaciente){
        log.info("Validando que el paciente {} no tenga otra cita activa...", idPaciente);

        if (citaRepository.existsByIdPacienteAndEstadoCitaInAndEstadoRegistro(
                idPaciente, ESTADOS_ACTIVOS, EstadoRegistro.ACTIVO))
            throw new ConflictoException(
                    "El paciente ya tiene una cita activa (PENDIENTE, CONFIRMADA o EN_CURSO)");
    }

    private MedicoResponse obtenerMedicoActivo(Long id){
        log.info("Buscando medico activo con id {} en el servicio remoto...", id);

        return medicoClient.obtenerMedicoActivoPorId(id);
    }

    private PacientesResponse obtenerPacienteActivo(Long id){
        log.info("Buscando paciente activo con id {} en el servicio remoto...", id);

        return pacienteClient.obtenerPacienteActivoPorId(id);
    }

    private PacientesResponse obtenerPacienteSinEstado(Long id){
        log.info("Buscando paciente sin estado con id {} en el servicio remoto...", id);

        return pacienteClient.obtenerPacienteSinEstadoPorId(id);
    }

    private MedicoResponse obtenerMedicoSinEstado(Long id){
        log.info("Buscando medico sin estado con id {} en el servicio remoto...", id);

        return medicoClient.obtenerMedicoSinEstadoPorId(id);
    }

    private void validarMedicoActivoDisponible(MedicoResponse medico){
        log.info("Validando si el medico activo esta disponible....");

        if (!DisponibilidadMedico.DISPONIBLE.getCodigo().equals(medico.idDisponibilidad()))
            throw new ConflictoException("El medico activo no esta disponible para consulta");
    }

    private void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad){
        log.info("Actualizando disponibilidad del medico en el servicio medico...");

        medicoClient.actualizarDisponibilidadMedico(idMedico, idDisponibilidad);

        log.info("Disponibilidad del medico actualizada en el servicio remoto");
    }

    private void cambiarDisponibilidadMedicoSegunEstadoCita(Long idMedico, EstadoCita estadoCita){

        switch (estadoCita){
            case PENDIENTE, CONFIRMADA ->
                actualizarDisponibilidadMedico(idMedico, DisponibilidadMedico.NO_DISPONIBLE.getCodigo());
            case FINALIZADA, CANCELADA ->
                actualizarDisponibilidadMedico(idMedico, DisponibilidadMedico.DISPONIBLE.getCodigo());
            case EN_CURSO ->
                actualizarDisponibilidadMedico(idMedico, DisponibilidadMedico.EN_CONSULTA.getCodigo());
        }
    }
}
