package com.rodrigo.commons.dto.medicos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de medico asociado a una cita")
public record DatosMedico(

        @Schema(description = "Nombre completo del medico ", example = "Christian Garcia Lopez")
        String nombre,

        @Schema(description = "Nombre completo del medico ", example = "123456789012")
        String cedulaProfesional,

        @Schema(description = "Nombre completo del medico ", example = "Ginecologo")
        String especialidad
) {
}
