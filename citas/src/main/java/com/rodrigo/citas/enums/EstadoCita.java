package com.rodrigo.citas.enums;

import com.rodrigo.commons.exceptions.DatoInvalidoException;
import com.rodrigo.commons.utils.ValoresNumericosUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor
@Getter
public enum EstadoCita {

    PENDIENTE(1L, "Pendiente de confirmar"),
    CONFIRMADA(2L, "Confirmada por el paciente"),
    EN_CURSO(3L, "Paciente llego a su cita"),
    FINALIZADA(4L, "Cita finalizada"),
    CANCELADA(5L, "Cita cancelada");

    private final Long codigo;
    private final String descripcion;

    public static EstadoCita obtenerEstadoCitaPorCodigo(Long codigo){
        ValoresNumericosUtils.validarLongPositivo(codigo,"El codigo es requerido y debe ser positivo");

        for (EstadoCita e: values()){
            if (Objects.equals(e.codigo, codigo)){
                return e;
            }
        }
        throw new DatoInvalidoException("Codigo de cita no valido: "+codigo);
    }

}
