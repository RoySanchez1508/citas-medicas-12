package com.rodrigo.commons.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "citas")
public interface CitasClient {

    @GetMapping("/paciente/{idPaciente}/bloquea-modificacion")
    boolean pacienteBloqueaModificacion(@PathVariable Long idPaciente);
}
