package com.rodrigo.commons.enums;

import com.rodrigo.commons.exceptions.DatoInvalidoException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor @Getter
public enum EspecialidadMedico {

    MEDICINA_GENERAL (1L, "Médicina general"),
    PEDIATRA (2L, "Pediatría"),
    CARDIOLOGIA (3L, "Cardiología"),
    DERMATOLOGIA (4L, "Dermatología"),
    NEUROLOGIA (5L, "Neurología"),
    GINECOLOGIA (6L, "Ginecología y Obstetricia"),
    PSIQUIATRA (7L, "Psiquiatría"),
    TRAUMATOLOGIA (8L, "Traumatología y Ortopedia"),
    ONCOLOGIA (9L, "Oncología"),
    OTORRINOLARINGOLOGIA (10L, "Otorrinolarongología"),
    OFTALMOLOGIA (11L, "Oftamología"),
    ENDOCRINOLOGIA (12L, "Endocrinología"),
    NEFROLOGIA (13L, "Nefrología"),
    REUMATOLOGIA (14L, "Reumatología"),
    UROLOGIA (15L, "Urología");


    private final Long codigo;

    private final String descripcion;

    public static EspecialidadMedico obtenerEspecialidadPorCodigo (Long codigo){

        for (EspecialidadMedico e : values()){

            if (Objects.equals(e.codigo, codigo))
                return e;
        }

        throw new DatoInvalidoException("Codigo de especialidad no valido: "+codigo);
    }
}
