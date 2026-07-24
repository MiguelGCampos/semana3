package com.miguel.citas.service;

import com.miguel.citas.dto.CitaRequest;
import com.miguel.citas.dto.CitaResponse;
import com.miguel.commons.services.CrudService;

public interface CitaService extends CrudService<CitaRequest, CitaResponse> {

    void actualizarEstadoCita(Long idCita, Long idEstadoCita);

    boolean pacienteTieneCitasActivas(Long idPaciente);

    boolean medicoTieneCitasActivas(Long idMedico);

}
