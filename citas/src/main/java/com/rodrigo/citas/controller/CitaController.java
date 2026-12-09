package com.rodrigo.citas.controller;

import com.rodrigo.citas.dto.CitaRequest;
import com.rodrigo.citas.dto.CitaResponse;
import com.rodrigo.citas.service.CitaService;
import com.rodrigo.commons.controller.CrudController;
import com.rodrigo.commons.docs.ProblemaDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "API Citas", description = "Metodos para la gestion de citas")
public class CitaController extends CrudController<CitaRequest, CitaResponse, CitaService> {

    public CitaController(CitaService service){
        super(service);
    }

    @Operation(
            summary = "Actualizar estado de la cita",
            description = "Actualiza el estado una cita utilizando"+
                    "el identificador de la cita y el identificador del nuevo estado"
    )
    @ApiResponse(responseCode = "204", description = "Estado de la cita actualiozado")
    @ApiResponse(responseCode = "409", description = "El estado de la cita no puede"+
            "actualizarse por regla de negocio",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @PatchMapping("/{idCita}/estado/{idEstado}")

    public ResponseEntity<Void> actualizarEstadoCita(
            @PathVariable @Positive(message = "El idCita debe ser positivo") Long idCita,
            @PathVariable @Positive(message = "El idEstado debe ser positivo") Long idEstado){

        service.actualizarEstadoCita(idCita, idEstado);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Paciente bloqueado por citas CONFIRMADA o EN_CURSO",
            description = "Usado por el servicio de pacientes (Feign) para la regla de integridad:" +
                    " no se puede actualizar ni eliminar lógicamente a un paciente con citas en" +
                    " estado CONFIRMADA o EN_CURSO"
    )
    @ApiResponse(responseCode = "200", description = "true si existe alguna cita bloqueante")
    @GetMapping("/paciente/{idPaciente}/bloquea-modificacion")
    public ResponseEntity<Boolean> pacienteBloqueaModificacion(
            @PathVariable @Positive(message = "El idPaciente debe ser positivo") Long idPaciente){

        return ResponseEntity.ok(service.pacienteTieneCitaConfirmadaoEnCurso(idPaciente));
    }
}
