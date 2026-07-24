package com.miguel.citas.controller;

import com.miguel.citas.dto.CitaRequest;
import com.miguel.citas.dto.CitaResponse;
import com.miguel.citas.service.CitaService;
import com.miguel.commons.controllers.CommonController;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class CitaController extends CommonController<CitaRequest, CitaResponse, CitaService> {
    public CitaController(CitaService service) {
        super(service);
    }

    @PatchMapping("/{idCita}/estado/{idEstado}")
    public ResponseEntity<Void> actualizarEstadoCita(
            @PathVariable @Positive(message = "El idCita debe ser positiva") Long idCita,
            @PathVariable @Positive(message = "El idEstado debe ser positiva") Long idEstado){
        service.actualizarEstadoCita(idCita, idEstado);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/paciente/{id}/citas-activas")
    public boolean pacienteTieneCitasActivas(@PathVariable Long id){
        return service.pacienteTieneCitasActivas(id);
    }

    @GetMapping("/medico/{id}/citas-activas")
    public boolean medicoTieneCitasActivas(@PathVariable Long id){
        return service.medicoTieneCitasActivas(id);
    }
}
