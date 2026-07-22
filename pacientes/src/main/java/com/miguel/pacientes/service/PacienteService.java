package com.miguel.pacientes.service;

import com.miguel.commons.dto.pacientes.PacienteRequest;
import com.miguel.commons.dto.pacientes.PacienteResponse;
import com.miguel.commons.services.CrudService;

public interface PacienteService extends CrudService<PacienteRequest, PacienteResponse> {
    PacienteResponse obtenerPacientePorIdSinEstado(Long id);
}
