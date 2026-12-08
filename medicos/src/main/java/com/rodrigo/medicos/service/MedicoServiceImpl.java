package com.rodrigo.medicos.service;

import com.rodrigo.commons.dto.medicos.MedicoRequest;
import com.rodrigo.commons.dto.medicos.MedicoResponse;
import com.rodrigo.commons.enums.DisponibilidadMedico;
import com.rodrigo.commons.enums.EspecialidadMedico;
import com.rodrigo.commons.enums.EstadoRegistro;
import com.rodrigo.commons.exceptions.ConflictoException;
import com.rodrigo.commons.exceptions.RecursoNoEncontradoException;
import com.rodrigo.medicos.entity.Medico;
import com.rodrigo.medicos.mapper.MedicoMapper;
import com.rodrigo.medicos.repository.MedicoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MedicoServiceImpl implements MedicoService{

    private final MedicoRepository medicoRepository;

    private final MedicoMapper medicoMapper;


    @Override
    @Transactional(readOnly = true)
    public List<MedicoResponse> listar() {

            log.info("Listando todos los médicos activos");

            return medicoRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                    .map(medicoMapper::entidadAResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MedicoResponse obtenerPorId(Long id) {
        return medicoMapper.entidadAResponse(obtenerMedicoActivoPorId(id));
    }


    @Override
    @Transactional(readOnly = true)
    public MedicoResponse obtenerMedicoPorIdSinEstado(Long id) {
        log.info("Buscando médico sin estado con id: {}", id);

        return medicoMapper.entidadAResponse(medicoRepository.findById(id).orElseThrow(
                () -> new RecursoNoEncontradoException(
                        "Médico sin estado no encontrado con id: " + id)
        ));
    }

    @Override
    public void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad) {

        Medico medico= obtenerMedicoActivoPorId(idMedico);

        log.info("Actualizando la disponibilidad de un medico con id {}", idMedico);

        DisponibilidadMedico nuevaDisponibilidad = DisponibilidadMedico
                .obtenerDisponibilidadPorCodigo(idDisponibilidad);

        DisponibilidadMedico disponibilidadAnterior = medico.getDisponibilidad();

        medico.actualizarDisponibilidad(nuevaDisponibilidad);

        log.info("Dsiponibilidad del medico activo con id {} cambio de {} a {} ",
                idMedico, disponibilidadAnterior, nuevaDisponibilidad);
    }

    @Override
    public MedicoResponse registrar(MedicoRequest request) {
        log.info("Resgistrando un nuevo medico... ");

        validarDatosUnicos(request);

        Medico medico = medicoMapper.requestAEntidad(request);

        medico.actualizarEspecialidad(
                EspecialidadMedico.obtenerEspecialidadPorCodigo(
                        request.idEspecialidad()));

        medicoRepository.saveAndFlush(medico);

        log.info("Nuevo medico registrado: {}", medico.obtenerNombreCompleto());

        return medicoMapper.entidadAResponse(medico);
    }

    @Override
    public MedicoResponse actualizar(MedicoRequest request, Long id) {
        Medico medico= obtenerMedicoActivoPorId(id);

        validarCambiosUnicos(request, id);

        log.info("Actualizando un medico activo con id {}", id);

        medico.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.edad(),
                request.email(),
                request.telefono(),
                request.cedulaProfesional(),
                EspecialidadMedico.obtenerEspecialidadPorCodigo(
                        request.idEspecialidad()));

        medicoRepository.saveAndFlush(medico);

        log.info("Medico con id {} actualizado", id);

        return medicoMapper.entidadAResponse(medico);
    }

    @Override
    public void eliminar(Long id) {

        Medico medico = obtenerMedicoActivoPorId(id);

        log.info("Eliminando al medico activo con id {} ", id);

        medico.eliminar();

        medicoRepository.saveAndFlush(medico);

        log.info("Meidoc activo con id {} eliminado" , id);
    }

    private Medico obtenerMedicoActivoPorId(Long id){
        log.info("Buscando medic activo con id: {}" ,id);

        return medicoRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Medico no encontrado con id {}"+ id)
                );
    }

    private void validarDatosUnicos (MedicoRequest request){

        log.info("Validando email único...");

        if (medicoRepository.existsByEmailIgnoreCaseAndEstadoRegistro(
                request.email().trim(), EstadoRegistro.ACTIVO))
            throw new ConflictoException(
                    "Ya existe un médico activo registrado con el email: " + request.email());

        log.info("Validando teléfono único...");

        if (medicoRepository.existsByTelefonoAndEstadoRegistro(
                request.telefono().trim(), EstadoRegistro.ACTIVO))
            throw new ConflictoException(
                    "Ya existe un médico activo registrado con el teléfono: " + request.telefono());

        log.info("Validando cédula profesional único...");

        if (medicoRepository.existsByCedulaProfesionalIgnoreCaseAndEstadoRegistro(
                request.cedulaProfesional().trim(), EstadoRegistro.ACTIVO))
            throw new ConflictoException(
                    "Ya existe un médico activo registrado con el cédula profesional: " + request.cedulaProfesional());
    }

    private void validarCambiosUnicos (MedicoRequest request, Long id){

        log.info("Validando cambio en email único...");

        if (medicoRepository.existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
                request.email().trim(), EstadoRegistro.ACTIVO, id))
            throw new ConflictoException(
                    "Ya existe un médico activo registrado con el email: " + request.email());

        log.info("Validando cambio en teléfono único...");

        if (medicoRepository.existsByTelefonoAndEstadoRegistroAndIdNot(
                request.telefono().trim(), EstadoRegistro.ACTIVO, id))
            throw new ConflictoException(
                    "Ya existe un médico activo registrado con el teléfono: " + request.telefono());

        log.info("Validando cambio en cédula profesional único...");

        if (medicoRepository.existsByCedulaProfesionalIgnoreCaseAndEstadoRegistroAndIdNot(
                request.cedulaProfesional().trim(), EstadoRegistro.ACTIVO, id))
            throw new ConflictoException(
                    "Ya existe un médico activo registrado con el cédula profesional: " + request.cedulaProfesional());
    }
}
