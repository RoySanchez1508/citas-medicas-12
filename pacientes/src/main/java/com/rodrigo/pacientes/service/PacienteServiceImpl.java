package com.rodrigo.pacientes.service;


import com.rodrigo.commons.clients.CitasClient;
import com.rodrigo.commons.dto.pacientes.PacientesRequest;
import com.rodrigo.commons.dto.pacientes.PacientesResponse;
import com.rodrigo.commons.enums.EstadoRegistro;
import com.rodrigo.commons.exceptions.ConflictoException;
import com.rodrigo.commons.exceptions.DatoInvalidoException;
import com.rodrigo.commons.exceptions.RecursoNoEncontradoException;
import com.rodrigo.pacientes.entity.Paciente;
import com.rodrigo.pacientes.mapper.PacienteMapper;
import com.rodrigo.pacientes.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PacienteServiceImpl implements PacienteService {

    private static final double IMC_MIN = 10.0;
    private static final double IMC_MAX = 50.0;

    private final PacienteRepository pacienteRepository;

    private final PacienteMapper pacienteMapper;

    private final CitasClient citasClient;

    @Override
    @Transactional(readOnly = true)
    public List<PacientesResponse> listar() {
        log.info("Listando todos los pacientes activos...");
        return pacienteRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(pacienteMapper::entidadAResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PacientesResponse obtenerPorId(Long id) {
        return pacienteMapper.entidadAResponse(obtenerPacienteActivo(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PacientesResponse obtenerSinValidarEstado(Long id) {
        log.info("Buscando paciente sin validar estado con id: {}", id);

        return pacienteMapper.entidadAResponse(
                pacienteRepository.findById(id).orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Paciente no encontrado con id: " + id)));
    }

    @Override
    public PacientesResponse registrar(PacientesRequest request) {

        log.info("Registrando un nuevo paciente...");

        validarImc(request);
        validarUnicidadEnActivos(request, null);

        Paciente paciente = pacienteMapper.requestAEntidad(
                request,
                calcularImc(request),
                generarNumExpediente(request));

        pacienteRepository.saveAndFlush(paciente);

        log.info("Nuevo paciente {} registrado ", paciente.obtenerNombreCompleto());

        return pacienteMapper.entidadAResponse(paciente);
    }

    @Override
    public PacientesResponse actualizar(PacientesRequest request, Long id) {
        Paciente paciente = obtenerPacienteActivo(id);

        log.info("Actualizando paciente con id: {}", id);

        validarPacienteSinCitasBloqueantes(id);
        validarImc(request);
        validarUnicidadEnActivos(request, id);

        paciente.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.edad(),
                request.peso(),
                request.estatura(),
                request.email(),
                request.telefono(),
                request.direccion(),
                calcularImc(request),
                generarNumExpediente(request));

        pacienteRepository.saveAndFlush(paciente);

        log.info("Datos del paciente {} actualizados",
                paciente.obtenerNombreCompleto());

        return pacienteMapper.entidadAResponse(paciente);
    }

    // Baja logica: nunca se elimina fisicamente, se marca ELIMINADO
    @Override
    public void eliminar(Long id) {
        Paciente paciente = obtenerPacienteActivo(id);

        log.info("Eliminando (baja logica) paciente con id: {}", id);

        validarPacienteSinCitasBloqueantes(id);

        paciente.marcarComoEliminado();

        pacienteRepository.saveAndFlush(paciente);

        log.info("Paciente {} eliminado", paciente.obtenerNombreCompleto());
    }


    private Paciente obtenerPacienteActivo(Long id) {
        return pacienteRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Paciente activo no encontrado con id: " + id));
    }

    // Regla de integridad con citas: no actualizar/eliminar si tiene citas CONFIRMADA o EN_CURSO
    private void validarPacienteSinCitasBloqueantes(Long id) {
        log.info("Consultando al servicio de citas si el paciente {} tiene citas bloqueantes...", id);

        if (citasClient.pacienteBloqueaModificacion(id))
            throw new ConflictoException(
                    "El paciente no puede modificarse o eliminarse porque tiene citas" +
                            " en estado CONFIRMADA o EN_CURSO");
    }


    private void validarImc(PacientesRequest request) {
        double imc = calcularImc(request);

        if (imc < IMC_MIN || imc > IMC_MAX)
            throw new DatoInvalidoException(
                    "El IMC calculado (" + imc + ") esta fuera del rango permitido de 10.0 a 50.0");
    }

    private double calcularImc(PacientesRequest request) {
        return request.peso() / (request.estatura() * request.estatura());
    }

    private String generarNumExpediente(PacientesRequest request) {
        log.info("Generando numero de expediente... ");

        StringBuilder expediente = new StringBuilder();

        for (char digito : request.telefono().trim().toCharArray()) {
            expediente.append(digito).append('X');
        }

        return expediente.toString();
    }


    private void validarUnicidadEnActivos(PacientesRequest request, Long id) {
        log.info("Validando email y telefono unicos... ");

        boolean emailTomado;
        boolean telefonoTomado;

        if (id == null) {
            emailTomado = pacienteRepository
                    .existsByEmailAndEstadoRegistro(request.email().trim(), EstadoRegistro.ACTIVO);
            telefonoTomado = pacienteRepository
                    .existsByTelefonoAndEstadoRegistro(request.telefono().trim(), EstadoRegistro.ACTIVO);
        } else {
            emailTomado = pacienteRepository
                    .existsByEmailAndEstadoRegistroAndIdNot(
                            request.email().trim(), EstadoRegistro.ACTIVO, id);
            telefonoTomado = pacienteRepository
                    .existsByTelefonoAndEstadoRegistroAndIdNot(
                            request.telefono().trim(), EstadoRegistro.ACTIVO, id);
        }

        if (emailTomado)
            throw new ConflictoException(
                    "Ya existe un paciente ACTIVO con el email: " + request.email());

        if (telefonoTomado)
            throw new ConflictoException(
                    "Ya existe un paciente ACTIVO con el telefono: " + request.telefono());
    }
}
