package com.rodrigo.commons.dto.pacientes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Datos necesarios para actualizar o crear un nuevo paciente (IMC y numero de expediente se autogeneran)")
public record PacientesRequest(

        @Schema(description = "Nombre del paciente", example = "Juan")
        @NotBlank(message = "El nombre es requerido")
        @Size(max = 50, message = "El nombre tiene que tener como maximo 50 caracteres")
        String nombre,

        @Schema(description = "Apellido paterno del paciente", example = "Pérez")
        @NotBlank(message = "El apellido paterno es requerido")
        @Size(max = 50, message = "El apellido paterno tiene que tener como maximo 50 caracteres")
        String apellidoPaterno,

        @Schema(description = "Apellido materno del paciente", example = "Gómez")
        @NotBlank(message = "El apellido materno es requerido")
        @Size(max = 50, message = "El apellido materno tiene que tener como maximo 50 caracteres")
        String apellidoMaterno,

        @Schema(description = "Edad del paciente (1 a 100)", example = "30")
        @NotNull(message = "La edad es requerida")
        @Min(value = 1, message = "La edad tiene que estar entre 1 y 100")
        @Max(value = 100, message = "La edad tiene que estar entre 1 y 100")
        Short edad,

        @Schema(description = "Peso del paciente en kilogramos (0.1 a 200)", example = "75.5")
        @NotNull(message = "El peso es requerido")
        @DecimalMin(value = "0.1", message = "El peso tiene que estar entre 0.1 y 200 kg")
        @DecimalMax(value = "200.0", message = "El peso tiene que estar entre 0.1 y 200 kg")
        Double peso,

        @Schema(description = "Estatura del paciente en metros (1.0 a 2.0)", example = "1.75")
        @NotNull(message = "La estatura es requerida")
        @DecimalMin(value = "1.0", message = "La estatura tiene que estar entre 1.0 y 2.0 m")
        @DecimalMax(value = "2.0", message = "La estatura tiene que estar entre 1.0 y 2.0 m")
        Double estatura,

        @Schema(description = "Correo electronico del paciente", example = "juan.perez@gmail.com")
        @NotBlank(message = "El email es requerido")
        @Email(message = "El correo no es valido")
        @Size(max = 100, message = "El email tiene que tener como maximo 100 caracteres")
        String email,

        @Schema(description = "Telefono de exactamente 10 digitos", example = "5512345678")
        @NotBlank(message = "El telefono es requerido")
        @Pattern(regexp = "^[0-9]{10}$", message = "El telefono tiene que ser de 10 digitos")
        String telefono,

        @Schema(description = "Direccion del paciente", example = "Av. Reforma 123, Colonia Centro, Ciudad de Mexico")
        @NotBlank(message = "La direccion es requerida")
        @Size(max = 150, message = "La direccion tiene que tener como maximo 150 caracteres")
        String direccion

) {
}
