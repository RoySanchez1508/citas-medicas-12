package com.rodrigo.pacientes.controller;

import com.rodrigo.commons.controller.CrudController;
import com.rodrigo.commons.docs.ProblemaDoc;
import com.rodrigo.commons.dto.pacientes.PacientesRequest;
import com.rodrigo.commons.dto.pacientes.PacientesResponse;
import com.rodrigo.pacientes.service.PacienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "API Pacientes", description = "Metodos para la gestion de pacientes")
public class PacienteController extends CrudController<PacientesRequest, PacientesResponse, PacienteService> {

    public PacienteController(PacienteService service) {
        super(service);
    }

    // Unico endpoint que no viene del CRUD generico:
    // consulta sin validar estado (puede devolver pacientes ELIMINADO)
    @GetMapping("/id-paciente/{id}")
    @Operation(summary = "Obtener paciente sin validar estado",
            description = "Permite consultar pacientes ELIMINADO; no aparecen en el listado normal.")
    @ApiResponse(responseCode = "200", description = "Paciente encontrado")
    @ApiResponse(responseCode = "404", description = "El registro no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<PacientesResponse> obtenerSinValidarEstado(
            @Parameter(description = "Id del registro", example = "1")
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id
    ) {
        return ResponseEntity.ok(service.obtenerSinValidarEstado(id));
    }
}
