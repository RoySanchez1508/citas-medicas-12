package com.rodrigo.commons.dto.pacientes;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informacion de un paciente")
public record PacientesResponse(

        @Schema(description = "ID unico del paciente", example = "1")
        Long id,

        @Schema(description = "Nombre completo del paciente", example = "Rodrigo Sánchez Aguilar")
        String nombre,

        @Schema(description = "Edad del paciente", example = "23")
        Short edad,

        @Schema(description = "Peso del paciente en kilogramos", example = "53.5")
        Double peso,

        @Schema(description = "Estatura del paciente en metros", example = "1.64")
        Double estatura,

        @Schema(description = "Indice de masa corporal autogenerado", example = "24.653061224489797")
        Double imc,

        @Schema(description = "Correo electronico del paciente", example = "juan.perez@gmail.com")
        String email,

        @Schema(description = "Telefono del paciente", example = "5512345678")
        String telefono,

        @Schema(description = "Direccion del paciente", example = "Av. Reforma 123, Colonia Centro, Ciudad de Mexico")
        String direccion,

        @Schema(description = "Numero de expediente autogenerado", example = "5X5X1X2X3X4X5X6X7X8X")
        String numExpediente
) {
}
