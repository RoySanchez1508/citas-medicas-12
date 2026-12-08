package com.rodrigo.pacientes.entity;


import com.rodrigo.commons.enums.EstadoRegistro;
import com.rodrigo.commons.utils.StringCustomUtils;
import com.rodrigo.commons.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(name = "PACIENTES")
@AllArgsConstructor
@NoArgsConstructor
@Getter @Builder
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PACIENTE")
    private Long id;

    @Column(name = "NOMBRE", length = 50, nullable = false)
    private String nombre;

    @Column(name = "APELLIDO_PATERNO", length = 50, nullable = false)
    private String apellidoPaterno;

    @Column(name = "APELLIDO_MATERNO", length = 50, nullable = false)
    private String apellidoMaterno;

    @Column(name = "EDAD", nullable = false)
    private Short edad;

    @Column(name = "PESO", nullable = false)
    private Double peso;

    @Column(name = "ESTATURA", nullable = false)
    private Double estatura;

    @Column(name = "IMC", nullable = false)
    private Double imc;

    @Column(name = "EMAIL", length = 100, nullable = false)
    private String email;

    @Column(name = "NUM_EXPEDIENTE", length = 20, nullable = false)
    private String numExpediente;

    @Column(name = "TELEFONO", length = 10, nullable = false)
    private String telefono;

    @Column(name = "DIRECCION", length = 150, nullable = false)
    private String direccion;

    @Builder.Default
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "ESTADO_REGISTRO", nullable = false, columnDefinition = "estado_registro")
    private EstadoRegistro estadoRegistro = EstadoRegistro.ACTIVO;

    public static void validarDatos(
            String nombre, String apellidoPaterno, String apellidoMaterno,
            Short edad, Double peso, Double estatura,
            String email, String telefono, String direccion) {

        StringCustomUtils.validarTamanio(nombre, 1, 50,
                "El nombre es requerido y debe tener entre 1 y 50 caracteres");
        StringCustomUtils.validarTamanio(apellidoPaterno, 1, 50,
                "El apellido paterno es requerido y debe tener entre 1 y 50 caracteres");
        StringCustomUtils.validarTamanio(apellidoMaterno, 1, 50,
                "El apellido materno es requerido y debe tener entre 1 y 50 caracteres");

        ValoresNumericosUtils.validarRangoEntero(
                edad == null ? null : edad.intValue(), 1, 100,
                "La edad es requerida y debe estar entre 1 y 100");

        ValoresNumericosUtils.validarRangoBigDecimal(
                peso == null ? null : BigDecimal.valueOf(peso),
                BigDecimal.valueOf(0.1), BigDecimal.valueOf(200),
                "El peso es requerido y debe estar entre 0.1 y 200 kg");

        ValoresNumericosUtils.validarRangoBigDecimal(
                estatura == null ? null : BigDecimal.valueOf(estatura),
                BigDecimal.valueOf(1.0), BigDecimal.valueOf(2.0),
                "La estatura es requerida y debe estar entre 1.0 y 2.0 m");

        StringCustomUtils.validarEmail(email,
                "El email es requerido y debe ser un correo valido de hasta 100 caracteres");
        StringCustomUtils.validarTelefono(telefono,
                "El telefono es requerido y debe tener exactamente 10 digitos");
        StringCustomUtils.validarTamanio(direccion, 1, 150,
                "La direccion es requerida y debe tener entre 1 y 150 caracteres");
    }

    public void asignarDatosClinicos(Double imc, String numExpediente) {
        String numExpedienteLimpio = numExpediente == null ? null : numExpediente.trim();

        ValoresNumericosUtils.validarNumeroRequerido(imc, "El IMC es requerido");
        StringCustomUtils.validarTamanio(numExpedienteLimpio, 1, 20,
                "El numero de expediente es requerido y debe tener hasta 20 caracteres");

        this.imc = imc;
        this.numExpediente = numExpedienteLimpio;
    }

    public static Paciente crear(
            String nombre, String apellidoPaterno, String apellidoMaterno,
            Short edad, Double peso, Double estatura,
            String email, String telefono, String direccion
    ){
        validarDatos(nombre, apellidoPaterno, apellidoMaterno,
                edad, peso, estatura, email, telefono, direccion);

        return Paciente.builder()
                .nombre(nombre.trim())
                .apellidoPaterno(apellidoPaterno.trim())
                .apellidoMaterno(apellidoMaterno.trim())
                .edad(edad)
                .peso(peso)
                .estatura(estatura)
                .email(email.trim().toLowerCase())
                .telefono(telefono.trim())
                .direccion(direccion.trim())
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();
    }

    public void actualizar(
            String nombre, String apellidoPaterno, String apellidoMaterno,
            Short edad, Double peso, Double estatura,
            String email, String telefono, String direccion,
            Double imc, String numExpediente) {

        validarDatos(nombre, apellidoPaterno, apellidoMaterno,
                edad, peso, estatura, email, telefono, direccion);

        asignarDatosClinicos(imc, numExpediente);

        this.nombre = nombre.trim();
        this.apellidoPaterno = apellidoPaterno.trim();
        this.apellidoMaterno = apellidoMaterno.trim();
        this.edad = edad;
        this.peso = peso;
        this.estatura = estatura;
        this.email = email.trim().toLowerCase();
        this.telefono = telefono.trim();
        this.direccion = direccion.trim();
    }

    public void marcarComoEliminado(){
        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }

    public String obtenerNombreCompleto(){
        return String.join(" ",
                this.getNombre(),
                this.getApellidoPaterno(),
                this.getApellidoMaterno());
    }
}
