package com.miguel.citas.service;

import com.miguel.citas.dto.CitaRequest;
import com.miguel.citas.dto.CitaResponse;
import com.miguel.citas.entity.Cita;
import com.miguel.citas.enums.EstadoCita;
import com.miguel.citas.mapper.CitaMapper;
import com.miguel.citas.repository.CitaRepository;
import com.miguel.commons.clients.MedicoClient;
import com.miguel.commons.clients.PacienteClient;
import com.miguel.commons.dto.medicos.MedicoResponse;
import com.miguel.commons.dto.pacientes.PacienteResponse;
import com.miguel.commons.enums.DisponibilidadMedico;
import com.miguel.commons.enums.EstadoRegistro;
import com.miguel.commons.exceptions.RecursoNoEncontradoException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j
public class CitaServiceImpl implements CitaService{

    private final CitaRepository citaRepository;

    private final CitaMapper citaMapper;

    private final MedicoClient medicoClient;
    private final PacienteClient pacienteClient;

    private final List<EstadoCita> estadosActivos = Arrays.stream(EstadoCita.values())
            .filter(EstadoCita::esActivo).toList();

    @Override
    @Transactional
    public void actualizarEstadoCita(Long idCita, Long idEstadoCita) {
        Cita cita = obtenerCitaOException(idCita);
        EstadoCita estadoAnterior = cita.getEstadoCita();
        EstadoCita nuevoEstado = EstadoCita.obtenerEstadoCitaPorCodigo(idEstadoCita);

        log.info("Actualizando estado de la cita {} de {} a {}", idCita, estadoAnterior, nuevoEstado);
        cita.actualizarEstadoCita(nuevoEstado);

        if (estadoAnterior == EstadoCita.CONFIRMADA && nuevoEstado == EstadoCita.EN_CURSO) {
            log.info("El médico {} inicia la consulta. Cambiando disponibilidad a EN_CONSULTA", cita.getIdMedico());
            medicoClient.actualizarDisponibilidadMedico(cita.getIdMedico(), DisponibilidadMedico.EN_CONSULTA.getCodigo(), true);
        }

        if (nuevoEstado == EstadoCita.CANCELADA || nuevoEstado == EstadoCita.FINALIZADA) {
            log.info("Liberando al médico {}. Cambiando disponibilidad a DISPONIBLE", cita.getIdMedico());
            medicoClient.actualizarDisponibilidadMedico(cita.getIdMedico(), DisponibilidadMedico.DISPONIBLE.getCodigo(), true);
        }

        log.info("Estado de la cita {} actualizado correctamente de {} a {}", idCita, estadoAnterior, nuevoEstado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CitaResponse> listar() {
        log.info("Listando todas las citas activas");
        return citaRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(cita-> citaMapper.entidadAResponse(cita,
                        obtenerPacienteSinEstado(cita.getIdPaciente()), obtenerMedicoSinEstado(cita.getIdMedico()))).toList();
    }

    @Override
    public CitaResponse obtenerPorId(Long id) {
        Cita cita = obtenerCitaOException(id);
        return citaMapper.entidadAResponse(obtenerCitaOException(id),
                obtenerPacienteSinEstado(cita.getIdPaciente()),
                obtenerMedicoSinEstado(cita.getIdMedico()));
    }

    @Override
    @Transactional
    public CitaResponse registrar(CitaRequest request) {
        log.info("Registrando cita");

        PacienteResponse paciente = obtenerPacienteActivo(request.idPaciente());
        MedicoResponse medico = obtenerMedicoActivo(request.idMedico());

        DisponibilidadMedico disponibilidadActual =
                DisponibilidadMedico.obtenerDisponibilidadPorCodigo(medico.idDisponibilidad());

        if (!disponibilidadActual.puedeAsignarseACita()) {
            log.warn("El médico {} no puede recibir citas. Estado actual: {}", medico.id(), disponibilidadActual);
            throw new IllegalStateException("El médico no está disponible para recibir citas");
        }

        if (citaRepository.existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
                request.idPaciente(), EstadoRegistro.ACTIVO, estadosActivos
        )) {
            log.warn("El paciente {} ya tiene una cita activa", request.idPaciente()
            );
            throw new IllegalStateException("El paciente ya tiene una cita activa");
        }

        Cita cita = citaMapper.requestAEntidad(request);

        try {
            log.info("Reservando médico {}", request.idMedico());
            medicoClient.actualizarDisponibilidadMedico(request.idMedico(),
                    DisponibilidadMedico.NO_DISPONIBLE.getCodigo(), true);
            citaRepository.save(cita);
            log.info("Cita registrada correctamente con id {}", cita.getId());
        } catch (Exception e) {
            log.error("Error registrando cita. Paciente {}, Médico {}",
                    request.idPaciente(), request.idMedico(), e);
            throw new IllegalStateException(
                    "No fue posible registrar la cita", e);
        }

        return citaMapper.entidadAResponse(
                cita,
                paciente,
                medico);
    }

    @Override
    @Transactional
    public CitaResponse actualizar(CitaRequest request, Long id) {
        Cita cita = obtenerCitaOException(id);
        log.info("Actualizando cita {}", id);

        Long medicoAnterior = cita.getIdMedico();
        Long pacienteAnterior = cita.getIdPaciente();

        boolean cambioMedico = !medicoAnterior.equals(request.idMedico());

        boolean cambioPaciente = !pacienteAnterior.equals(request.idPaciente());

        if (cambioPaciente) {
            boolean pacienteTieneCita = citaRepository.existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
                            request.idPaciente(),
                            EstadoRegistro.ACTIVO,
                            estadosActivos);
            if (pacienteTieneCita) {
                throw new IllegalStateException("El paciente ya tiene una cita activa");
            }
        }

        if (cambioMedico) {
            MedicoResponse nuevoMedico = obtenerMedicoActivo(request.idMedico());
            DisponibilidadMedico disponibilidad = DisponibilidadMedico.obtenerDisponibilidadPorCodigo(
                            nuevoMedico.idDisponibilidad());

            if (!disponibilidad.puedeAsignarseACita()) {
                throw new IllegalStateException("El nuevo médico no puede recibir citas");
            }
            medicoClient.actualizarDisponibilidadMedico(request.idMedico(), DisponibilidadMedico.NO_DISPONIBLE.getCodigo(), true);
            medicoClient.actualizarDisponibilidadMedico(medicoAnterior, DisponibilidadMedico.DISPONIBLE.getCodigo(), true);
        }

        cita.actualizar(
                request.idPaciente(),
                request.idMedico(),
                request.fechaCita(),
                request.sintomas());
        log.info("Cita {} actualizada correctamente", id);
        return citaMapper.entidadAResponse(
                cita,
                obtenerPacienteSinEstado(cita.getIdPaciente()),
                obtenerMedicoSinEstado(cita.getIdMedico()));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Cita cita = obtenerCitaOException(id);
        EstadoCita estadoAnterior = cita.getEstadoCita();

        log.info("Eliminando cita {} con estado {}", id, estadoAnterior);
        cita.eliminar();

        if (estadoAnterior == EstadoCita.PENDIENTE) {
            log.info("Liberando médico {} porque la cita pendiente fue eliminada", cita.getIdMedico());
            medicoClient.actualizarDisponibilidadMedico(cita.getIdMedico(), DisponibilidadMedico.DISPONIBLE.getCodigo(), true);
        }

        log.info("Cita {} eliminada correctamente", id);
    }

    public MedicoResponse obtenerMedicoActivo(Long id){
        log.info("Bucando medico activo con id {} en el servicio remoto...", id);
        return medicoClient.obtenerMedicoActivoPorId(id);
    }

    public MedicoResponse obtenerMedicoSinEstado(Long id){
        log.info("Bucando medico sin estado con id {} en el servicio remoto...", id);
        return medicoClient.obtenerMedicoSinEstadoPorId(id);
    }

    public PacienteResponse obtenerPacienteActivo(Long id){
        log.info("Bucando paciente activo con id {} en el servicio remoto...", id);
        return pacienteClient.obtenerPacienteActivoPorId(id);
    }

    public PacienteResponse obtenerPacienteSinEstado(Long id){
        log.info("Bucando paciente sin estado con id {} en el servicio remoto...", id);
        return pacienteClient.obtenerPacienteSinEstadoPorId(id);
    }

    private Cita obtenerCitaOException(Long id){
        log.info("Buscando cita con id: {}",id);

        return citaRepository.findById(id).orElseThrow(
                ()->new RecursoNoEncontradoException("Cita no encontrada con id: "+id));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean pacienteTieneCitasActivas(Long idPaciente) {
        return citaRepository.existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
                idPaciente,
                EstadoRegistro.ACTIVO,
                estadosActivos);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean medicoTieneCitasActivas(Long idMedico) {
        return citaRepository.existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(
                idMedico,
                EstadoRegistro.ACTIVO,
                estadosActivos);
    }

}
