package com.miguel.medicos.service;

import com.miguel.commons.dto.medicos.MedicoRequest;
import com.miguel.commons.dto.medicos.MedicoResponse;
import com.miguel.commons.services.CrudService;

public interface MedicoService extends CrudService<MedicoRequest, MedicoResponse> {
    MedicoResponse obtenerMedicoPorIdSinEstado(Long id);

    void actualizarDisponibilidad(
            Long idMedico,
            Long idDisponibilidad,
            boolean desdeCita);
}
