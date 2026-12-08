package com.rodrigo.commons.dto.pacientes;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un paciente asociado a una cita")
public record DatosPaciente(

        @Schema(description = "Nombre completo del paciente", example = "Christian Garcia Lopez")
        String nombre,

        @Schema(description = "Numero de expediente del paciente", example = "12353576535744667378")
        String numExpediente,

        @Schema(description = "Edad del paciente", example = "18 años")
        String edad,

        @Schema(description = "Peso del paciente", example = "80.5 kg")
        String peso,

        @Schema(description = "Estatura del paciente", example = "1.80 m")
        String estatura,

        @Schema(description = "IMC del paciente", example = "22.2 Peso normal")
        String imc,

        @Schema(description = "Telefono del paciente", example = "2462003467")
        String telefono
) {
}
