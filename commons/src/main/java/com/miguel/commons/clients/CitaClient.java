package com.miguel.commons.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "citas")
public interface CitaClient {

    @GetMapping("/paciente/{id}/citas-activas")
    boolean pacienteTieneCitasActivas(@PathVariable Long id);

    @GetMapping("/medico/{id}/citas-activas")
    boolean medicoTieneCitasActivas(@PathVariable Long id);
}
