package com.miguel.pacientes.service;

import com.miguel.commons.clients.CitaClient;
import com.miguel.commons.dto.pacientes.PacienteRequest;
import com.miguel.commons.dto.pacientes.PacienteResponse;
import com.miguel.commons.enums.EstadoRegistro;
import com.miguel.commons.exceptions.RecursoNoEncontradoException;
import com.miguel.pacientes.entity.Paciente;
import com.miguel.pacientes.mapper.PacienteMapper;
import com.miguel.pacientes.repository.PacienteRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j
public class PacienteServiceImpl implements PacienteService{

    private final PacienteRepository pacienteRepository;

    private final PacienteMapper pacienteMapper;

    private final CitaClient citaClient;


    @Override
    @Transactional(readOnly = true)
    public PacienteResponse obtenerPacientePorIdSinEstado(Long id) {
        return pacienteMapper.entidadAResponse(pacienteRepository.findById(id)
                .orElseThrow(()->new RecursoNoEncontradoException(
                        "Paciente sin estado no encontrado")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PacienteResponse> listar() {
        return pacienteRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(pacienteMapper::entidadAResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PacienteResponse obtenerPorId(Long id) {
        return pacienteMapper.entidadAResponse(obtenerPacienteActivoOException(id));
    }

    @Override
    public PacienteResponse registrar(PacienteRequest request) {
        log.info("Registrando nuevo paciente");

        Paciente paciente = pacienteMapper.requestAEntidad(request);

        validarDatosUnicos(request);

        paciente.asignarImc();
        paciente.asignarNumExpediente();

        pacienteRepository.save(paciente);

        log.info("Nuevo paciente {} registrado", paciente.getNombre());

        return pacienteMapper.entidadAResponse(paciente);
    }

    @Override
    public PacienteResponse actualizar(PacienteRequest request, Long id) {
        Paciente paciente = obtenerPacienteActivoOException(id);

        log.info("Actualizando paciente con id: {} ", id);

        validarCambiosUnicos(request, id);

        paciente.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.edad(),
                request.peso(),
                request.estatura(),
                request.email(),
                request.telefono(),
                request.direccion()
        );
        log.info("Paciente con id {} actualizado", id);

        return pacienteMapper.entidadAResponse(paciente);
    }

    @Override
    public void eliminar(Long id) {
        Paciente paciente = obtenerPacienteActivoOException(id);
        log.info("Eliminando paciente con id {}...", id);
        if (citaClient.pacienteTieneCitasActivas(id)) {
            log.warn("El paciente {} tiene citas activas", id);
            throw new IllegalStateException("No es posible eliminar el paciente porque tiene citas activas");
        }
        paciente.eliminar();
        log.info("Paciente {} eliminado correctamente", id);
    }

    private Paciente obtenerPacienteActivoOException(Long id){
        return pacienteRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(()->new RecursoNoEncontradoException(
                        "Paciente activo no encontrado con id: {}"));
    }

    public void validarDatosUnicos(PacienteRequest request){
        log.info("Validando email único...");
        if(pacienteRepository.existsByEmailIgnoreCaseAndEstadoRegistro(
                request.email().trim(), EstadoRegistro.ACTIVO
        )){
            throw new IllegalArgumentException("Ya existe un paciente activo registrado con el email: "+request.email());
        }
        log.info("Validando teléfono único...");
        if(pacienteRepository.existsByTelefonoIgnoreCaseAndEstadoRegistro(
                request.telefono().trim(), EstadoRegistro.ACTIVO
        )){
            throw new IllegalArgumentException("Ya existe un paciente activo registrado con el teléfono: "+request.telefono());
        }
    }

    public void validarCambiosUnicos(PacienteRequest request, Long id){
        log.info("Validando email único...");
        if(pacienteRepository.existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
                request.email().trim(), EstadoRegistro.ACTIVO, id
        )){
            throw new IllegalArgumentException("Ya existe un paciente activo registrado con el email: "+request.email());
        }
        log.info("Validando teléfono único...");
        if(pacienteRepository.existsByTelefonoIgnoreCaseAndEstadoRegistroAndIdNot(
                request.telefono().trim(), EstadoRegistro.ACTIVO, id
        )){
            throw new IllegalArgumentException("Ya existe un paciente activo registrado con el teléfono: "+request.telefono());
        }
    }
}
