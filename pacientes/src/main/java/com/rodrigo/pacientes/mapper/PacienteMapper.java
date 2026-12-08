package com.rodrigo.pacientes.mapper;

import com.rodrigo.commons.dto.pacientes.PacientesRequest;
import com.rodrigo.commons.dto.pacientes.PacientesResponse;
import com.rodrigo.commons.mapper.CommonMapper;
import com.rodrigo.pacientes.entity.Paciente;
import org.springframework.stereotype.Component;

@Component
public class PacienteMapper implements CommonMapper<PacientesRequest, PacientesResponse, Paciente> {

    @Override
    public Paciente requestAEntidad(PacientesRequest request) {

        return request == null
                ? null
                : Paciente.crear(
                        request.nombre(),
                        request.apellidoPaterno(),
                        request.apellidoMaterno(),
                        request.edad(),
                        request.peso(),
                        request.estatura(),
                        request.email(),
                        request.telefono(),
                        request.direccion());
    }

    public Paciente requestAEntidad(PacientesRequest request, Double imc, String numExpediente) {

        if (request == null) return null;

        Paciente paciente = requestAEntidad(request);
        paciente.asignarDatosClinicos(imc, numExpediente);
        return paciente;
    }

    @Override
    public PacientesResponse entidadAResponse(Paciente entidad) {

        return entidad == null
                ? null
                : new PacientesResponse(
                        entidad.getId(),
                        entidad.obtenerNombreCompleto(),
                        entidad.getEdad(),
                        entidad.getPeso(),
                        entidad.getEstatura(),
                        entidad.getImc(),
                        entidad.getEmail(),
                        entidad.getTelefono(),
                        entidad.getDireccion(),
                        entidad.getNumExpediente());
    }
}