package com.rodrigo.commons.enums;

import com.rodrigo.commons.exceptions.DatoInvalidoException;
import com.rodrigo.commons.utils.StringCustomUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor
@Getter
public enum DisponibilidadMedico {

    DISPONIBLE (1L, "Disponible para atender pascientes"),
    EN_CONSULTA (2L, "Atendiendo a un pasciente actualimente"),
    FUERA_DE_TURNO (3L, "No se encuentra en turno"),
    DE_GUARDIA (4L, "Disponible bajo guardoa"),
    NO_DISPONIBLE (5L, "No disponible por el momento");

    private final Long codigo;

    private final String descripcion;

    public static DisponibilidadMedico obtenerDisponibilidadPorCodigo (Long codigo){


        for (DisponibilidadMedico d : values()){

            if (Objects.equals(d.codigo, codigo))
                return d;
        }

        throw new DatoInvalidoException("Codigo de disponibilidad no valido: "+codigo);
    }
}
