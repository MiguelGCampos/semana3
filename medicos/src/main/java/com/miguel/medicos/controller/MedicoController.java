package com.miguel.medicos.controller;


import com.miguel.commons.controllers.CommonController;
import com.miguel.commons.dto.medicos.MedicoRequest;
import com.miguel.commons.dto.medicos.MedicoResponse;
import com.miguel.medicos.service.MedicoService;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
public class MedicoController extends CommonController<MedicoRequest, MedicoResponse, MedicoService> {
    public MedicoController(MedicoService service){super(service);}

    @GetMapping("/id-medico/{id}")
    public ResponseEntity<MedicoResponse> obtenerMedicoPorIdSinEstado(
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id){
        return ResponseEntity.ok(service.obtenerMedicoPorIdSinEstado(id));
    }

    @PutMapping("/{idMedico}/disponibilidad/{idDisponibilidad}")
    public ResponseEntity<Void> actualizarDisponibilidad(
            @PathVariable Long idMedico,
            @PathVariable Long idDisponibilidad,
            @RequestParam(defaultValue = "false") boolean desdeCita){

        service.actualizarDisponibilidad(
                idMedico,
                idDisponibilidad,
                desdeCita
        );

        return ResponseEntity.ok().build();
    }

}
