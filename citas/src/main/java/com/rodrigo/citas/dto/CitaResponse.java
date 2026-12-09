package com.rodrigo.citas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rodrigo.commons.dto.medicos.DatosMedico;
import com.rodrigo.commons.dto.pacientes.DatosPaciente;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Informacion de una cita medica registrada")
public record CitaResponse(

        @Schema(description = "Identificador unico de la cita", example = "1")
        Long id,

        @Schema(description = "Informacion del paciente asociada a la cita")
        DatosPaciente paciente,

        @Schema(description = "Informacion del medico que atendera la cita")
        DatosMedico medico,

        @Schema(description = "Fecha y hora programda de la cita ", example = "25/09/2027 10:30",
        type = "string",
        format = "date-time")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        LocalDateTime fechaCita,

        @Schema(description = "Descripcion de los sintomas por el paciente ",
                example = "El paciente presenta dolores d cabeza y friebe")
        String sintomas,

        @Schema(description = "Estado de la cita actual ", example = "Confirmada por el paciente")
        String estadoCita

) {
}
